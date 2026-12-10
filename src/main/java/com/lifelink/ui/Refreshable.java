package com.lifelink.ui;

/** Implemented by every page so it can reload its data from the database when shown. */
public interface Refreshable {
    void refresh();
}
