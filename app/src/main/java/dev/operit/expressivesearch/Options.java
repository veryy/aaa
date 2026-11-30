package dev.operit.expressivesearch;

final class Options {
    static final String FILE = "display";
    static final String TARGET = "com.heytap.quicksearchbox";
    static final String[] KEYS = { "style", "suggestions", "apps", "words", "hot", "history" };
    static final String[][] LAYOUTS = {
        { "layout_main_search_bar" },
        { "layout_search_suggest", "search_suggest_item", "item_chip_search_suggestion" },
        { "view_card_app_suggest_new", "view_card_app_suggest_v3" },
        { "recommend_search_word_card_view", "recommend_search_sug_card_view_item" },
        { "hot_word_panel_fragment", "view_hot_word", "card_item_hot_word", "card_item_hot_word_single_column" },
        { "home_history_item", "history_chain_item" },
        { "search_home_new_activity" }
    };

    static int group(String name) {
        for (int i = 0; i < LAYOUTS.length; i++) {
            for (String layout : LAYOUTS[i]) if (layout.equals(name)) return i;
        }
        return -1;
    }
}