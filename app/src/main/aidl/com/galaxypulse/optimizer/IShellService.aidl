package com.galaxypulse.optimizer;

interface IShellService {
    /**
     * Executes a shell command inside the Shizuku privileged process (shell/root).
     * Returns a String array: [exitCode, stdout, stderr].
     */
    String[] execCommand(String command);

    /** Returns the effective UID of the Shizuku process (2000=shell, 0=root). */
    int getUid();

    /** Terminates the UserService process when requested. */
    void destroy();
}
