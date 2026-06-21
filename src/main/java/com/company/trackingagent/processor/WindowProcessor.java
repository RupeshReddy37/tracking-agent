package com.company.trackingagent.processor;

import com.company.trackingagent.model.ActivityStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WindowProcessor {

    public WindowChangeResult process(String currentWindow, String newWindow) {
        if (newWindow == null || newWindow.isBlank()) {
            return new WindowChangeResult(false, currentWindow);
        }
        if (currentWindow != null && currentWindow.equals(newWindow)) {
            return new WindowChangeResult(false, currentWindow);
        }
        return new WindowChangeResult(true, newWindow);
    }

    public static class WindowChangeResult {
        private final boolean changed;
        private final String newWindow;

        public WindowChangeResult(boolean changed, String newWindow) {
            this.changed = changed;
            this.newWindow = newWindow;
        }

        public boolean isChanged() {
            return changed;
        }

        public String getNewWindow() {
            return newWindow;
        }
    }
}