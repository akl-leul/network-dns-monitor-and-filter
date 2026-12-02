package com.sit.ipmanager.infrastructure.discovery;

/**
 * Immutable result returned by executing a native OS discovery command.
 */
public record CommandResult(int exitCode, String stdout, String stderr, boolean timedOut) {

    public CommandResult {
        stdout = stdout != null ? stdout : "";
        stderr = stderr != null ? stderr : "";
    }

    public boolean isSuccess() {
        return !timedOut && exitCode == 0;
    }
}
