package org.mynion.knockoutplugin.utils;

final class ServerVersion {
    private ServerVersion() {}

    static boolean isPaper263(String version) {
        return version != null && version.matches("26\\.3(?:\\.build\\..*)?");
    }
}
