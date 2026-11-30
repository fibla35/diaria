package com.fibla.diaria;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Lets the web app ask the home-screen widget to redraw after data changes. */
@CapacitorPlugin(name = "DiariaWidget")
public class WidgetPlugin extends Plugin {
    @PluginMethod
    public void refresh(PluginCall call) {
        try {
            DiariaWidget.refreshAll(getContext());
        } catch (Exception ignored) {
        }
        call.resolve();
    }
}
