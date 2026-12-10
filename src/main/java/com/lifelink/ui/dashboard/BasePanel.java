package com.lifelink.ui.dashboard;

import com.lifelink.ui.Refreshable;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.ModernScrollBarUI;
import com.lifelink.ui.components.Toast;
import com.lifelink.ui.components.VStack;
import com.lifelink.utilities.AsyncTask;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Parent of every dashboard screen. Provides consistent padding, async loading
 * (database work never blocks the UI) and uniform success / error feedback.
 */
public abstract class BasePanel extends JPanel implements Refreshable {

    protected final DashboardShell shell;

    /** Something that may throw a checked exception (used for user actions). */
    @FunctionalInterface
    protected interface Action {
        void run() throws Exception;
    }

    protected BasePanel(DashboardShell shell) {
        super(new BorderLayout());
        this.shell = shell;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
    }

    /** Loads data in the background then updates the UI on the Swing thread. */
    protected <T> void load(Callable<T> work, Consumer<T> onSuccess) {
        AsyncTask.run(work, onSuccess, e -> Dialogs.error(this, e));
    }

    /** Runs a user action, shows a toast on success and refreshes the screen. */
    protected void act(Action action, String successMessage) {
        try {
            action.run();
            if (successMessage != null) Toast.show(this, successMessage);
            refresh();
            shell.refreshBell();
        } catch (Exception e) {
            Dialogs.error(this, e);
        }
    }

    /** For pages with a long vertical layout: wraps a stack in a scroll pane. */
    protected JScrollPane scrollable(VStack stack) {
        setBorder(BorderFactory.createEmptyBorder());
        stack.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        return ModernScrollBarUI.scroll(stack);
    }

    /** Optional argument passed when another page opens this one. */
    public void receive(Object argument) { }

    protected JComponent self() {
        return this;
    }
}
