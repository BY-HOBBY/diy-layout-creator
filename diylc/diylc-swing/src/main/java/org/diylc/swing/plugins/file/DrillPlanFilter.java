/*

    DIY Layout Creator (DIYLC).
    Copyright (c) 2009-2025 held jointly by the individual authors.

    This file is part of DIYLC.

    DIYLC is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    DIYLC is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with DIYLC.  If not, see <http://www.gnu.org/licenses/>.

*/
package org.diylc.swing.plugins.file;

import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.diylc.components.chassis.ChassisPanel;
import org.diylc.core.IDIYComponent;
import org.diylc.filter.IMirroringFilter;
import org.diylc.filter.LayerFilter;

/**
 * Keeps the chassis layer and mirrors each enclosure drawn from the inside, together with the
 * parts centred on it, about the enclosure's own centre, so that it stays where it is on the
 * page. Chassis parts on no enclosure are mirrored as one group about their common centre, since
 * nothing says which side they are drawn from and the inside is the default.
 */
class DrillPlanFilter implements IMirroringFilter {

  private static final LayerFilter CHASSIS_FILTER = new LayerFilter(IDIYComponent.CHASSIS);

  private final Map<ChassisPanel, Area> outlines = new LinkedHashMap<ChassisPanel, Area>();
  private final AffineTransform looseMirror;

  public DrillPlanFilter(List<IDIYComponent<?>> components) {
    for (IDIYComponent<?> component : components) {
      if (component instanceof ChassisPanel enclosure) {
        outlines.put(enclosure, getOutline(enclosure));
      }
    }
    List<IDIYComponent<?>> loose = new ArrayList<IDIYComponent<?>>();
    for (IDIYComponent<?> component : components) {
      if (testComponent(component) && !(component instanceof ChassisPanel)
          && findEnclosure(component) == null) {
        loose.add(component);
      }
    }
    looseMirror = loose.isEmpty() ? null : mirrorAbout(getBounds(loose).getCenterX());
  }

  @Override
  public boolean testComponent(IDIYComponent<?> component) {
    return CHASSIS_FILTER.testComponent(component);
  }

  @Override
  public AffineTransform getMirror(IDIYComponent<?> component) {
    ChassisPanel enclosure =
        component instanceof ChassisPanel panel ? panel : findEnclosure(component);
    if (enclosure == null) {
      return looseMirror;
    }
    if (enclosure.getView() != ChassisPanel.View.INSIDE) {
      return null;
    }
    return mirrorAbout(outlines.get(enclosure).getBounds2D().getCenterX());
  }

  private ChassisPanel findEnclosure(IDIYComponent<?> component) {
    if (component.getControlPointCount() == 0) {
      return null;
    }
    Rectangle2D bounds = getBounds(Collections.<IDIYComponent<?>>singletonList(component));
    Point2D center = new Point2D.Double(bounds.getCenterX(), bounds.getCenterY());
    for (Map.Entry<ChassisPanel, Area> entry : outlines.entrySet()) {
      if (entry.getValue().contains(center)) {
        return entry.getKey();
      }
    }
    return null;
  }

  private static Rectangle2D getBounds(List<IDIYComponent<?>> components) {
    Rectangle2D bounds = null;
    for (IDIYComponent<?> component : components) {
      for (int i = 0; i < component.getControlPointCount(); i++) {
        Point2D point = component.getControlPoint(i);
        if (bounds == null) {
          bounds = new Rectangle2D.Double(point.getX(), point.getY(), 0, 0);
        } else {
          bounds.add(point);
        }
      }
    }
    return bounds == null ? new Rectangle2D.Double() : bounds;
  }

  private static AffineTransform mirrorAbout(double x) {
    return new AffineTransform(-1, 0, 0, 1, 2 * x, 0);
  }

  private static Area getOutline(ChassisPanel enclosure) {
    Area outline = new Area(enclosure.getTopPanel());
    for (Rectangle2D side : enclosure.getSidePanels()) {
      outline.add(new Area(side));
    }
    return outline;
  }
}
