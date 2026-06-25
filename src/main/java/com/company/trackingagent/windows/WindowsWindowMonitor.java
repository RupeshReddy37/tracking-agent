package com.company.trackingagent.windows;

import com.company.trackingagent.model.ActiveWindowInfo;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Psapi;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WindowsWindowMonitor {

    public ActiveWindowInfo getActiveWindow() {

        char[] windowText = new char[1024];

        HWND hwnd = User32.INSTANCE.GetForegroundWindow();

        User32.INSTANCE.GetWindowText(
                hwnd,
                windowText,
                1024
        );

        String windowTitle = Native.toString(windowText).trim();
        String processName = resolveProcessName(hwnd);

        ActiveWindowInfo info = new ActiveWindowInfo();

        info.setWindowTitle(windowTitle);
        info.setProcessName(processName);
        info.setApplicationName(resolveApplicationName(processName, windowTitle));
        info.setDocumentTitle(resolveDocumentTitle(windowTitle, info.getApplicationName(), processName));

        return info;
    }

    public String getActiveWindowTitle() {

        return getActiveWindow().getWindowTitle();
    }

    private String resolveProcessName(HWND hwnd) {

        if (hwnd == null) {
            return null;
        }

        IntByReference processId = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(hwnd, processId);

        WinNT.HANDLE process = Kernel32.INSTANCE.OpenProcess(
                WinNT.PROCESS_QUERY_INFORMATION | WinNT.PROCESS_VM_READ,
                false,
                processId.getValue());

        if (process == null) {
            return null;
        }

        try {
            char[] processName = new char[1024];
            int length = Psapi.INSTANCE.GetModuleFileNameExW(
                    process,
                    null,
                    processName,
                    processName.length);

            if (length <= 0) {
                return null;
            }

            return extractFileName(Native.toString(processName));
        } finally {
            Kernel32.INSTANCE.CloseHandle(process);
        }
    }

    private String resolveApplicationName(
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

    private String resolveDocumentTitle(
            String windowTitle,
            String applicationName,
            String processName) {

        if (windowTitle == null || windowTitle.isBlank()) {
            return null;
        }

        if (applicationName == null || applicationName.isBlank()) {
            return windowTitle;
        }

        String suffix = " - " + applicationName;

        if (windowTitle.endsWith(suffix)) {
            return windowTitle.substring(
                    0,
                    windowTitle.length() - suffix.length());
        }

        String browserTitle = stripBrowserSuffix(windowTitle, applicationName, processName);
        if (browserTitle != null) {
            return browserTitle;
        }

        return windowTitle;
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

        return String.join(" - ", java.util.Arrays.copyOfRange(parts, 0, endExclusive));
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

    private String extractFileName(String path) {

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

    private String tailWindowPart(String windowTitle) {

        if (windowTitle == null || windowTitle.isBlank()) {
            return "Unknown";
        }

        String[] parts = windowTitle.split(" - ");

        return parts[parts.length - 1];
    }
}
