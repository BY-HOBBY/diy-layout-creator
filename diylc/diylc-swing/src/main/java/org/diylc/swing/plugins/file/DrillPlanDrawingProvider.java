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

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.EnumSet;

import org.diylc.swingframework.IDrawingProvider;

import org.diylc.common.DrawOption;
import org.diylc.common.IPlugInPort;

/**
 * {@link IDrawingProvider} that draws a 1:1 drilling template of the chassis layer on a single
 * page, laid out as on the canvas. An enclosure drawn from the inside is mirrored in place,
 * because the template is taped to its outside face.
 *
 * @author Branislav Stojkovic
 */
public class DrillPlanDrawingProvider implements IDrawingProvider {

  private IPlugInPort plugInPort;

  public DrillPlanDrawingProvider(IPlugInPort plugInPort) {
    super();
    this.plugInPort = plugInPort;
  }

  @Override
  public Dimension getSize() {
    return plugInPort.getCanvasDimensions(false, false);
  }

  @Override
  public int getPageCount() {
    return 1;
  }

  @Override
  public void draw(int page, Graphics g, double zoomFactor) {
    plugInPort.draw((Graphics2D) g,
        EnumSet.of(DrawOption.ANTIALIASING, DrawOption.OUTLINE_MODE, DrawOption.MONOCHROMATIC,
            DrawOption.LIGHT_THEME),
        new DrillPlanFilter(plugInPort.getCurrentProject().getComponents()), zoomFactor, null,
        null);
  }
}
