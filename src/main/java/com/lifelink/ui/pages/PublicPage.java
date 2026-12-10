package com.lifelink.ui.pages;

import com.lifelink.ui.Refreshable;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.MaxWidthLayout;
import com.lifelink.ui.components.ModernScrollBarUI;
import com.lifelink.ui.components.VStack;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AsyncTask;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Base class for public website pages: a vertically scrolling stack of full-width
 * "bands", each holding centred content with a maximum width, plus the shared footer.
 */
public abstract class PublicPage extends JPanel implements Refreshable {

    public static final int CONTENT_WIDTH = 1180;

    protected final PublicSite site;
    protected final VStack body = new VStack(0);
    protected final JScrollPane scroll;

    protected PublicPage(PublicSite site) {
        super(new BorderLayout());
        this.site = site;
        setBackground(Theme.BG);
        scroll = ModernScrollBarUI.scroll(body);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(Theme.BG);
        add(scroll, BorderLayout.CENTER);
    }

    /** Adds a full-width band with a centred content column. */
    protected JPanel band(JComponent content, Color background, int padTop, int padBottom) {
        JPanel band = new JPanel(new MaxWidthLayout(CONTENT_WIDTH));
        band.setOpaque(background != null);
        if (background != null) band.setBackground(background);
        band.setBorder(BorderFactory.createEmptyBorder(padTop, 32, padBottom, 32));
        band.add(content);
        body.add(band);
        return band;
    }

    protected void addFooter() {
        body.add(new SiteFooter(site));
    }

    @Override
    public void refresh() {
        scroll.getVerticalScrollBar().setValue(0);
    }

    protected <T> void load(Callable<T> work, Consumer<T> onSuccess) {
        AsyncTask.run(work, onSuccess, e -> {
            if (site.getFrame().isDatabaseOnline()) Dialogs.error(this, e);
        });
    }
}
