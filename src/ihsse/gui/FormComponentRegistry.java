package ihsse.gui;

import java.awt.Component;
import java.awt.Container;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;

/**
 * Connects the existing, themed components (and their listeners/models) to the
 * NetBeans form. Only the component arrangement is owned by GUI Builder.
 */
final class FormComponentRegistry {
    private final Map<String, Component> components = new LinkedHashMap<>();
    private final Component excluded;

    FormComponentRegistry(Container root) {
        this(root, null);
    }

    FormComponentRegistry(Container root, Component excluded) {
        this.excluded = excluded;
        collect(root, "root");
        for (Component component : components.values()) {
            if (component == excluded) continue;
            if (component instanceof JPanel) {
                ((JPanel) component).removeAll();
            } else if (component instanceof JTabbedPane) {
                ((JTabbedPane) component).removeAll();
            } else if (component instanceof JScrollPane) {
                ((JScrollPane) component).setViewportView(null);
            } else if (component instanceof JSplitPane) {
                ((JSplitPane) component).setLeftComponent(null);
                ((JSplitPane) component).setRightComponent(null);
            }
        }
    }

    Component get(String path) {
        Component component = components.get(path);
        if (component == null) throw new IllegalArgumentException("Unknown form component: " + path);
        return component;
    }

    private void collect(Component component, String path) {
        Component stored = component;
        if (component instanceof Box.Filler) {
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            spacer.setMinimumSize(component.getMinimumSize());
            spacer.setPreferredSize(component.getPreferredSize());
            spacer.setMaximumSize(component.getMaximumSize());
            stored = spacer;
        }
        components.put(path, stored);
        if (component == excluded) return;
        Component[] children = children(component);
        for (int i = 0; i < children.length; i++) collect(children[i], path + "/" + i);
    }

    static Component[] children(Component component) {
        if (component instanceof JScrollPane) {
            Component view = ((JScrollPane) component).getViewport().getView();
            return view == null ? new Component[0] : new Component[]{view};
        }
        if (component instanceof JTabbedPane) {
            JTabbedPane tabs = (JTabbedPane) component;
            Component[] result = new Component[tabs.getTabCount()];
            for (int i = 0; i < result.length; i++) result[i] = tabs.getComponentAt(i);
            return result;
        }
        if (component instanceof JSplitPane) {
            JSplitPane split = (JSplitPane) component;
            return new Component[]{split.getLeftComponent(), split.getRightComponent()};
        }
        if (component instanceof JPanel || component instanceof Box) {
            return ((Container) component).getComponents();
        }
        return new Component[0];
    }
}
