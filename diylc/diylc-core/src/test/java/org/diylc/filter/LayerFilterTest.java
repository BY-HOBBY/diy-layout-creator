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
package org.diylc.filter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.geom.Point2D;

import org.diylc.components.composite.CompositeComponent;
import org.diylc.core.IDIYComponent;
import org.diylc.core.annotations.ComponentDescriptor;
import org.diylc.testcomponents.OnePointTestComponent;
import org.junit.Test;

public class LayerFilterTest {

  private final LayerFilter chassis = new LayerFilter(IDIYComponent.CHASSIS);

  @Test
  public void testKeepsComponentsOnItsLayer() {
    assertTrue(chassis.testComponent(new ChassisPart()));
  }

  @Test
  public void testDropsComponentsOnOtherLayers() {
    assertFalse(chassis.testComponent(new OnePointTestComponent()));
  }

  @Test
  public void testCompositeIsOnTheLayerOfItsLowestPart() {
    CompositeComponent composite = new CompositeComponent();
    composite.getChildComponents().add(new ChassisPart());
    composite.getChildComponents()
        .add(new OnePointTestComponent("P1", null, new Point2D.Double(0, 0)));

    assertTrue(chassis.testComponent(composite));
    assertFalse(new LayerFilter(IDIYComponent.COMPONENT).testComponent(composite));
  }

  @ComponentDescriptor(name = "Chassis Part Test", category = "Test", author = "Test",
      description = "test", instanceNamePrefix = "CP", zOrder = IDIYComponent.CHASSIS + 0.1)
  public static class ChassisPart extends OnePointTestComponent {

    private static final long serialVersionUID = 1L;
  }
}
