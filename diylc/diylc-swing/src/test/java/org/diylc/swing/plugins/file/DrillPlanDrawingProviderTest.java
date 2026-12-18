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
import static org.junit.Assert.assertTrue;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

import org.diylc.TestBase;
import org.diylc.common.Display;
import org.diylc.components.chassis.ChassisHole;
import org.diylc.components.chassis.ChassisPanel;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;
import org.junit.Test;

public class DrillPlanDrawingProviderTest extends TestBase {

  @Test
  public void testAllEnclosuresOnOnePage() {
    addEnclosure(0, ChassisPanel.View.INSIDE);
    addEnclosure(210, ChassisPanel.View.OUTSIDE);

    assertEquals(1, new DrillPlanDrawingProvider(presenter).getPageCount());
  }

  // the hole sits near the left edge of the panel, so it shows on the right when mirrored
  @Test
  public void testEnclosureDrawnFromInsideIsMirroredInPlace() {
    addEnclosure(0, ChassisPanel.View.INSIDE);
    addHole(55);

    BufferedImage page = render();

    assertTrue(hasInk(page, 140, 150));
    assertFalse(hasInk(page, 50, 60));
  }

  @Test
  public void testEnclosureDrawnFromOutsideIsNotMirrored() {
    addEnclosure(0, ChassisPanel.View.OUTSIDE);
    addHole(55);

    BufferedImage page = render();

    assertTrue(hasInk(page, 50, 60));
    assertFalse(hasInk(page, 140, 150));
  }

  @Test
  public void testEachEnclosureKeepsItsOwnView() {
    addEnclosure(0, ChassisPanel.View.INSIDE);
    addHole(55);
    addEnclosure(210, ChassisPanel.View.OUTSIDE);
    addHole(265);

    BufferedImage page = render();

    assertTrue(hasInk(page, 140, 150));
    assertTrue(hasInk(page, 260, 270));
    assertFalse(hasInk(page, 350, 360));
  }

  private void addEnclosure(double x, ChassisPanel.View view) {
    ChassisPanel enclosure = new ChassisPanel();
    enclosure.setView(view);
    enclosure.setHeight(new Size(0d, SizeUnit.mm));
    enclosure.setControlPoint(new Point2D.Double(mm(x), 0), 0);
    enclosure.setControlPoint(new Point2D.Double(mm(x + 200), mm(100)), 1);
    presenter.getCurrentProject().getComponents().add(enclosure);
  }

  private void addHole(double x) {
    ChassisHole hole = new ChassisHole();
    hole.setDisplay(Display.NONE);
    hole.setDiameter(new Size(10d, SizeUnit.mm));
    hole.setControlPoint(new Point2D.Double(mm(x), mm(50)), 0);
    presenter.getCurrentProject().getComponents().add(hole);
  }

  private BufferedImage render() {
    presenter.getCurrentProject().setWidth(new Size(42d, SizeUnit.cm));
    DrillPlanDrawingProvider provider = new DrillPlanDrawingProvider(presenter);
    Dimension size = provider.getSize();
    BufferedImage image =
        new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
    Graphics2D g2d = image.createGraphics();
    provider.draw(0, g2d, 1d);
    g2d.dispose();
    return image;
  }

  // looks for dark pixels between two distances from the left, in millimetres, along the row
  // through the holes' centres
  private boolean hasInk(BufferedImage page, double fromMm, double toMm) {
    double scale = page.getWidth() / mm(420);
    int y = (int) (mm(50) * scale);
    for (int x = (int) (mm(fromMm) * scale); x < mm(toMm) * scale; x++) {
      if ((page.getRGB(x, y) & 0xff) < 128) {
        return true;
      }
    }
    return false;
  }

  private static double mm(double value) {
    return new Size(value, SizeUnit.mm).convertToPixels();
  }
}
