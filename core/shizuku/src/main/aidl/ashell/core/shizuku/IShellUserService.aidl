package ashell.core.shizuku;

import ashell.core.shizuku.IShellProcess;

interface IShellUserService {
    void destroy() = 16777114;
    IShellProcess newProcess(in String[] cmd, in String[] env, in String dir, IBinder clientToken) = 1;
    int getUid() = 2;
    String uninstallPackage(String packageName, int userId, boolean keepData, long versionCode) = 3;

    /**
     * Runs cmd once, to completion, and returns a JSON object with exit/output/timedOut.
     *
     * Callers that only need the finished result use this instead of newProcess: one Binder round
     * trip instead of three file descriptors, and no client-side stream pumping.
     */
    String execute(in String[] cmd, in String[] env, String dir, int timeoutSeconds) = 4;

    /** True when the helper runs as uid 0, false when it runs as shell. */
    boolean isRoot() = 5;
}
