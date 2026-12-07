package dev.ad.tv;

enum FeedPage {
    FEED(R.string.feed_list),
    FAVORITES(R.string.favorites),
    CONTINUE(R.string.continue_watching);

    final int label;

    FeedPage(int label) {
        this.label = label;
    }

    FeedPage next() {
        switch (this) {
            case FEED: return FAVORITES;
            case FAVORITES: return CONTINUE;
            default: return FEED;
        }
    }
}
