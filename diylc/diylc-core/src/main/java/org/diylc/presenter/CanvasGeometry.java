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
package org.diylc.presenter;

import java.awt.Dimension;

import org.diylc.core.Project;

/**
 * The size of the canvas a project is drawn on, and of the extra space around the project.
 */
public class CanvasGeometry {

  // of the longer side of the project, added on every side
  public static double EXTRA_SPACE = 0.25;

  private CanvasGeometry() {}

  public static double getExtraSpace(Project project) {
    double width = project.getWidth().convertToPixels();
    double height = project.getHeight().convertToPixels();
    double targetExtraSpace = EXTRA_SPACE * Math.max(width, height);
    return CalcUtils.roundToGrid(targetExtraSpace,
        project.getGridSpacing().scale(project.getDotSpacing()));
  }

  public static Dimension getCanvasDimensions(Project project, Double zoomLevel,
      boolean includeExtraSpace) {
    double width = project.getWidth().convertToPixels();
    double height = project.getHeight().convertToPixels();

    if (includeExtraSpace) {
      double extraSpace = getExtraSpace(project);
      width += 2 * extraSpace;
      height += 2 * extraSpace;
    }

    width *= zoomLevel;
    height *= zoomLevel;

    return new Dimension((int) width, (int) height);
  }
}
