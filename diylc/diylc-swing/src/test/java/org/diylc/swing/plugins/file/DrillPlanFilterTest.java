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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import org.diylc.components.chassis.ChassisHole;
import org.diylc.components.chassis.ChassisPanel;
import org.diylc.components.electromechanical.DrillHole;
import org.diylc.core.IDIYComponent;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;
import org.junit.Test;

public class DrillPlanFilterTest {

  private final List<IDIYComponent<?>> components = new ArrayList<IDIYComponent<?>>();

  @Test
  public void testKeepsOnlyTheChassisLayer() {
    DrillPlanFilter filter = new DrillPlanFilter(components);

    assertTrue(filter.testComponent(hole(10)));
    assertFalse(filter.testComponent(new DrillHole()));
  }

  @Test
  public void testInsideEnclosureAndItsPartsMirrorAboutItsCentre() {
    ChassisPanel enclosure = enclosure(0, ChassisPanel.View.INSIDE);
    ChassisHole hole = hole(30);
    DrillPlanFilter filter = new DrillPlanFilter(components);

    assertEquals(mm(170), mirroredX(filter, enclosure, mm(30)), 1e-6);
    assertEquals(mm(170), mirroredX(filter, hole, mm(30)), 1e-6);
  }

  @Test
  public void testOutsideEnclosureIsNotMirrored() {
    ChassisPanel enclosure = enclosure(0, ChassisPanel.View.OUTSIDE);
    ChassisHole hole = hole(30);
    DrillPlanFilter filter = new DrillPlanFilter(components);

    assertNull(filter.getMirror(enclosure));
    assertNull(filter.getMirror(hole));
  }

  @Test
  public void testPartsOnNoEnclosureMirrorAboutTheirCommonCentre() {
    enclosure(0, ChassisPanel.View.OUTSIDE);
    ChassisHole left = hole(250);
    ChassisHole right = hole(350);
    DrillPlanFilter filter = new DrillPlanFilter(components);

    assertEquals(mm(350), mirroredX(filter, left, mm(250)), 1e-6);
    assertEquals(mm(250), mirroredX(filter, right, mm(350)), 1e-6);
  }

  private ChassisPanel enclosure(double x, ChassisPanel.View view) {
    ChassisPanel enclosure = new ChassisPanel();
    enclosure.setView(view);
    enclosure.setHeight(new Size(0d, SizeUnit.mm));
    enclosure.setControlPoint(new Point2D.Double(mm(x), 0), 0);
    enclosure.setControlPoint(new Point2D.Double(mm(x + 200), mm(100)), 1);
    components.add(enclosure);
    return enclosure;
  }

  private ChassisHole hole(double x) {
    ChassisHole hole = new ChassisHole();
    hole.setControlPoint(new Point2D.Double(mm(x), mm(50)), 0);
    components.add(hole);
    return hole;
  }

  private static double mirroredX(DrillPlanFilter filter, IDIYComponent<?> component, double x) {
    return filter.getMirror(component).transform(new Point2D.Double(x, 0), null).getX();
  }

  private static double mm(double value) {
    return new Size(value, SizeUnit.mm).convertToPixels();
  }
}
