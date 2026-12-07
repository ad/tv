package dev.ad.tv;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

final class ContinueWatching {
    static final Uri URI = Uri.parse("content://dev.ad.soap.continue/episodes");
    private static final Uri QUERY_URI = URI.buildUpon().appendQueryParameter("includeUnknownDuration", "true").build();
    private static final String SOAP = "dev.ad.soap";

    record Episode(FeedItem item, int season, int number, long position, long duration, Uri link) {
        boolean open(Context context) {
            return Apps.start(context, new Intent(Intent.ACTION_VIEW, link).setPackage(SOAP).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }

        int progress() {
            return (int) (position * 100 / duration);
        }
    }

    private ContinueWatching() {}

    static boolean available(Context context) {
        ProviderInfo provider = context.getPackageManager().resolveContentProvider(URI.getAuthority(), 0);
        return provider != null && SOAP.equals(provider.packageName);
    }

    static List<Episode> read(Context context) {
        if (!available(context)) return List.of();
        List<Episode> episodes = new ArrayList<>();
        try (Cursor rows = query(context.getContentResolver())) {
            if (rows == null) return episodes;
            while (rows.moveToNext()) {
                String key = "soap:" + rows.getInt(rows.getColumnIndexOrThrow("sid"));
                String title = rows.getString(rows.getColumnIndexOrThrow("title"));
                String art = rows.getString(rows.getColumnIndexOrThrow("art"));
                String cover = rows.getString(rows.getColumnIndexOrThrow("cover"));
                int season = rows.getInt(rows.getColumnIndexOrThrow("season"));
                int number = rows.getInt(rows.getColumnIndexOrThrow("episode"));
                long position = rows.getLong(rows.getColumnIndexOrThrow("position"));
                long duration = rows.getLong(rows.getColumnIndexOrThrow("duration"));
                Uri link = Uri.parse(rows.getString(rows.getColumnIndexOrThrow("uri")));
                FeedItem item = new FeedItem(key, title, "", true, art.isEmpty() ? null : art, cover, null, null);
                episodes.add(new Episode(item, season, number, position, duration, link));
            }
        } catch (RuntimeException e) {
            Log.w("TvHome", "Не удалось загрузить список «Продолжить просмотр»", e);
        }
        return episodes;
    }

    private static Cursor query(ContentResolver resolver) {
        try {
            return resolver.query(QUERY_URI, null, null, null, null);
        } catch (IllegalArgumentException e) {
            return resolver.query(URI, null, null, null, null);
        }
    }
}
