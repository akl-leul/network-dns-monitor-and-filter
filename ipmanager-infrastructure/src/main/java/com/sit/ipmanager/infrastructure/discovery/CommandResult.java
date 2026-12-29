package com.sit.ipmanager.infrastructure.discovery;

/**
 * Stores the result of running a native operating system command.
 *
 * It contains the command's exit code, standard output, error output, and
 * whether the command exceeded its allowed execution time. The record is
 * immutable, so its values cannot be reassigned after it is created.
 */
public record CommandResult(
        int exitCode,
        String stdout,
        String stderr,
        boolean timedOut
) {

    /**
     * Ensures that the output fields are never null.
     *
     * If either standard output or error output is null, it is replaced
     * with an empty string.
     */
    public CommandResult {
        stdout = stdout != null ? stdout : "";
        stderr = stderr != null ? stderr : "";
    }

    /**
     * Checks whether the command finished successfully.
     *
     * A command is considered successful only when it did not time out
     * and its exit code is zero.
     *
     * @return {@code true} if the command completed without timing out
     *         and returned an exit code of zero; {@code false} otherwise
     */
    public boolean isSuccess() {
        return !timedOut && exitCode == 0;
    }
}
