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
package org.diylc;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.EnumSet;

import org.diylc.common.DrawOption;
import org.diylc.core.IDIYComponent;
import org.junit.Test;

/**
 * Exports draw without touching what the canvas records, and anything that reads areas without a
 * canvas having painted gets them recorded first.
 */
public class AreaRecordingTests extends TestBase {

  @Test
  public void testExportRecordsNothing() throws Exception {
    IDIYComponent<?> resistor = addResistor();

    Graphics2D g2d = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB).createGraphics();
    presenter.draw(g2d, EnumSet.of(DrawOption.ANTIALIASING), null, null, null, null);
    g2d.dispose();

    assertNull(presenter.getComponentAreaIndex().getComponentArea(resistor));
  }

  @Test
  public void testCanvasRecordsWhileItPaints() {
    IDIYComponent<?> resistor = addResistor();

    Graphics2D g2d = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB).createGraphics();
    presenter.drawCanvas(g2d, EnumSet.of(DrawOption.ZOOM), null, null);
    g2d.dispose();

    assertNotNull(presenter.getComponentAreaIndex().getComponentArea(resistor));
  }

  @Test
  public void testNetlistRecordsTheAreasNoCanvasHasDrawn() throws Exception {
    IDIYComponent<?> resistor = addResistor();

    presenter.extractNetlists(false);

    assertNotNull(presenter.getComponentAreaIndex().getComponentArea(resistor));
  }

  private IDIYComponent<?> addResistor() {
    instantiateTwoClick("Passive", "Resistor", new Point(1000, 1000), new Point(1200, 1000));
    return presenter.getCurrentProject().getComponents().get(0);
  }
}
