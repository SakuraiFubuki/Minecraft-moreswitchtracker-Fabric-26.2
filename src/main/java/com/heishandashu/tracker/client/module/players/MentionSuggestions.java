package com.heishandashu.tracker.client.module.players;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class MentionSuggestions {
    public static final int MAX_ROWS = 8;
    private static int selected;
    private static String lastQuery = "";

    private MentionSuggestions() {
    }

    public static MentionSuggestions.Token tokenAt(String text, int cursor) {
        if (text != null && !text.isEmpty() && cursor > 0) {
            int limit = Math.min(cursor, text.length());
            int at = text.lastIndexOf(64, limit - 1);
            if (at < 0) {
                return null;
            } else if (at > 0 && !Character.isWhitespace(text.charAt(at - 1))) {
                return null;
            } else {
                String query = text.substring(at + 1, limit);
                if (query.length() > 16) {
                    return null;
                } else {
                    for (int i = 0; i < query.length(); i++) {
                        if (!isNameChar(query.charAt(i))) {
                            return null;
                        }
                    }

                    return new MentionSuggestions.Token(at, query);
                }
            }
        } else {
            return null;
        }
    }

    private static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    public static List<MentionSuggestions.Suggestion> matches(String query) {
        String needle = query == null ? "" : query.toLowerCase(Locale.ROOT);
        List<MentionSuggestions.Suggestion> found = new ArrayList<>();

        for (PlayerInfo info : online()) {
            String name = info.getProfile().name();
            if (needle.isEmpty() || name.toLowerCase(Locale.ROOT).startsWith(needle)) {
                found.add(new MentionSuggestions.Suggestion(info.getProfile().id(), name));
            }
        }

        return found;
    }

    private static List<PlayerInfo> online() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return List.of();
        } else {
            List<PlayerInfo> players = new ArrayList<>(connection.getOnlinePlayers());
            players.sort(Comparator.comparing(info -> info.getProfile().name(), String.CASE_INSENSITIVE_ORDER));
            return players;
        }
    }

    public static void syncSelection(String query, int matchCount) {
        if (!query.equals(lastQuery)) {
            lastQuery = query;
            selected = 0;
        }

        selected = matchCount <= 0 ? 0 : Math.floorMod(selected, matchCount);
    }

    public static int selected() {
        return selected;
    }

    public static void move(int delta, int matchCount) {
        if (matchCount <= 0) {
            selected = 0;
        } else {
            selected = Math.floorMod(selected + delta, matchCount);
        }
    }

    public static void reset() {
        selected = 0;
        lastQuery = "";
    }

    public static String completedText(String text, MentionSuggestions.Token token, MentionSuggestions.Suggestion suggestion) {
        if (text != null && token != null && suggestion != null) {
            int insertEnd = token.atIndex() + 1 + token.query().length();
            if (insertEnd > text.length()) {
                insertEnd = text.length();
            }

            String before = text.substring(0, Math.min(token.atIndex(), text.length()));
            String after = text.substring(insertEnd);
            return before + "@" + suggestion.name() + " " + after;
        } else {
            return null;
        }
    }

    public static int completedCursor(MentionSuggestions.Token token, MentionSuggestions.Suggestion suggestion) {
        return token.atIndex() + 1 + suggestion.name().length() + 1;
    }

    public record Suggestion(UUID uuid, String name) {
    }

    public record Token(int atIndex, String query) {
    }
}
