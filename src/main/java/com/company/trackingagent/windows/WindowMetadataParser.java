package com.company.trackingagent.windows;

import java.util.Arrays;

import org.springframework.stereotype.Component;

@Component
public class WindowMetadataParser {

    public String resolveApplicationName(
            String processName,
            String windowTitle) {

        if (processName == null || processName.isBlank()) {
            return tailWindowPart(windowTitle);
        }

        return switch (processName.toLowerCase()) {
            case "code.exe" -> "Visual Studio Code";
            case "msedge.exe" -> "Microsoft Edge";
            case "chrome.exe" -> "Google Chrome";
            case "firefox.exe" -> "Mozilla Firefox";
            case "explorer.exe" -> "File Explorer";
            case "notepad.exe" -> "Notepad";
            default -> stripExe(processName);
        };
    }

    public String resolveDocumentTitle(
            String windowTitle,
            String applicationName,
            String processName) {

        if (windowTitle == null || windowTitle.isBlank()) {
            return null;
        }

        if (applicationName == null || applicationName.isBlank()) {
            return windowTitle;
        }

        String browserTitle = stripBrowserSuffix(windowTitle, applicationName, processName);
        if (browserTitle != null) {
            return browserTitle;
        }

        String suffix = " - " + applicationName;

        if (windowTitle.endsWith(suffix)) {
            return windowTitle.substring(
                    0,
                    windowTitle.length() - suffix.length());
        }

        return windowTitle;
    }

    public String extractFileName(String path) {

        if (path == null || path.isBlank()) {
            return path;
        }

        int lastBackslash = path.lastIndexOf('\\');
        int lastSlash = path.lastIndexOf('/');
        int index = Math.max(lastBackslash, lastSlash);

        if (index < 0 || index == path.length() - 1) {
            return path;
        }

        return path.substring(index + 1);
    }

    private String stripBrowserSuffix(
            String windowTitle,
            String applicationName,
            String processName) {

        if (!isBrowserProcess(processName)) {
            return null;
        }

        String[] parts = windowTitle.split(" - ");
        if (parts.length < 2) {
            return windowTitle;
        }

        int endExclusive = parts.length;
        String lastPart = normalizeTitlePart(parts[endExclusive - 1]);
        String normalizedApplication = normalizeTitlePart(applicationName);

        if (!lastPart.equalsIgnoreCase(normalizedApplication)) {
            return null;
        }

        endExclusive--;

        if (endExclusive > 1 && isBrowserProfileName(parts[endExclusive - 1])) {
            endExclusive--;
        }

        return String.join(" - ", Arrays.copyOfRange(parts, 0, endExclusive));
    }

    private boolean isBrowserProcess(String processName) {

        if (processName == null) {
            return false;
        }

        return switch (processName.toLowerCase()) {
            case "msedge.exe", "chrome.exe", "firefox.exe" -> true;
            default -> false;
        };
    }

    private boolean isBrowserProfileName(String value) {

        if (value == null) {
            return false;
        }

        return normalizeTitlePart(value).matches("(?i)(personal|profile|default|work)(\\s+\\d+)?");
    }

    private String normalizeTitlePart(String value) {

        return value == null ? "" : value.replaceAll("\\p{Cf}", "").trim();
    }

    private String stripExe(String processName) {

        if (processName.toLowerCase().endsWith(".exe")) {
            return processName.substring(0, processName.length() - 4);
        }

        return processName;
    }

    private String tailWindowPart(String windowTitle) {

        if (windowTitle == null || windowTitle.isBlank()) {
            return "Unknown";
        }

        String[] parts = windowTitle.split(" - ");

        return parts[parts.length - 1];
    }
}
