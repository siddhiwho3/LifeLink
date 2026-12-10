package com.lifelink.utilities;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * GENERIC helper that runs database work on a background thread (SwingWorker)
 * and delivers the result back on the Swing Event Dispatch Thread, so the UI
 * never freezes while MySQL is being queried.
 *
 * Usage:  AsyncTask.run(() -> dao.findAll(), list -> table.setRows(list), this::showError);
 */
public final class AsyncTask {

    private AsyncTask() { }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    onError.accept(cause instanceof Exception ? (Exception) cause : new Exception(cause));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    onError.accept(e);
                }
            }
        }.execute();
    }
}
