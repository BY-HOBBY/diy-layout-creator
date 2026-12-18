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
package org.diylc.components;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.text.DecimalFormat;

import org.diylc.awt.StringUtils;
import org.diylc.common.Display;
import org.diylc.common.HorizontalAlignment;
import org.diylc.common.ObjectCache;
import org.diylc.common.VerticalAlignment;
import org.diylc.core.ComponentState;
import org.diylc.core.DrawingContext;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;
import org.diylc.utils.Constants;

/**
 * Draws round holes the same way for every component that has them, and writes the sizes that
 * holes and cutouts show as their value.
 */
public class HolePainter {

  public static Size STROKE_WIDTH = new Size(1.0d, SizeUnit.px);
  public static Size CROSSHAIR_WIDTH = new Size(1.0d, SizeUnit.px);
  public static Size LABEL_GAP = new Size(0.5d, SizeUnit.mm);

  private static final String DIAMETER_SIGN = "\u00D8";
  private static final String TIMES_SIGN = "\u00D7";

  private HolePainter() {}

  /**
   * Draws the hole as a white circle with a crosshair on its centre. The circle stays filled in
   * outline mode: Gerber export draws in outline mode and takes the drill from that fill.
   */
  public static void drawHole(Graphics2D g2d, Point2D center, double diameter, Color color,
      ComponentState componentState, DrawingContext context) {
    Ellipse2D circle = new Ellipse2D.Double(center.getX() - diameter / 2,
        center.getY() - diameter / 2, diameter, diameter);
    g2d.setColor(Color.white);
    g2d.fill(circle);

    if (componentState == ComponentState.SELECTED
        || componentState == ComponentState.DRAGGING) {
      g2d.setColor(AbstractComponent.SELECTION_COLOR);
    } else {
      g2d.setColor(context.isOutlineMode() ? context.getTheme().getOutlineColor() : color);
    }
    g2d.setStroke(
        ObjectCache.getInstance().fetchBasicStroke((float) STROKE_WIDTH.convertToPixels()));
    g2d.draw(circle);

    // a short cross on the centre, for the centre punch
    double crosshairLength = diameter * 0.4;
    g2d.setStroke(
        ObjectCache.getInstance().fetchBasicStroke((float) CROSSHAIR_WIDTH.convertToPixels()));
    g2d.draw(new Line2D.Double(center.getX() - crosshairLength / 2, center.getY(),
        center.getX() + crosshairLength / 2, center.getY()));
    g2d.draw(new Line2D.Double(center.getX(), center.getY() - crosshairLength / 2,
        center.getX(), center.getY() + crosshairLength / 2));
  }

  public static void drawHoleIcon(Graphics2D g2d, int width, int height, Color color) {
    int diameter = width * 3 / 4 / 2 * 2 + 1;
    int crosshairLength = diameter * 2 / 5;
    g2d.setColor(Color.white);
    g2d.fillOval((width - diameter) / 2, (height - diameter) / 2, diameter, diameter);
    g2d.setColor(color);
    g2d.drawOval((width - diameter) / 2, (height - diameter) / 2, diameter, diameter);
    g2d.drawLine((width - crosshairLength) / 2, height / 2, (width + crosshairLength) / 2,
        height / 2);
    g2d.drawLine(width / 2, (height - crosshairLength) / 2, width / 2,
        (height + crosshairLength) / 2);
  }

  /**
   * Draws the label to the right of a hole, so that it leaves the crosshair clear.
   */
  public static void drawHoleLabel(Graphics2D g2d, String label, Point2D center, double diameter,
      Color color, ComponentState componentState, DrawingContext context) {
    drawLabel(g2d, label, center.getX() + diameter / 2 + LABEL_GAP.convertToPixels(),
        center.getY(), HorizontalAlignment.LEFT, color, componentState, context);
  }

  /**
   * Draws the label centred in a cutout.
   */
  public static void drawCutoutLabel(Graphics2D g2d, String label, Point2D center, Color color,
      ComponentState componentState, DrawingContext context) {
    drawLabel(g2d, label, center.getX(), center.getY(), HorizontalAlignment.CENTER, color,
        componentState, context);
  }

  /**
   * @return what a hole or cutout with the given name and size shows, or null when it shows
   *         nothing
   */
  public static String getLabel(Display display, String name, String size) {
    switch (display) {
      case NAME:
        return name;
      case VALUE:
        return size.isEmpty() ? null : size;
      case BOTH:
        // stacked, so that the label of a hole stays narrow beside it
        return size.isEmpty() ? name : name + "<br>" + size;
      default:
        return null;
    }
  }

  /**
   * @return the diameter as it was entered, such as 3 mm or 0.375 in across
   */
  public static String formatDiameter(Size diameter) {
    if (diameter == null) {
      return "";
    }
    return DIAMETER_SIGN + new DecimalFormat("0.###").format(diameter.getValue()) + " "
        + diameter.getUnit();
  }

  /**
   * @return the diameter of a round cutout, in millimetres or inches
   */
  public static String formatDiameter(double diameter, boolean metric) {
    return DIAMETER_SIGN + formatLength(diameter, metric) + unit(metric);
  }

  /**
   * @return the width and height of a cutout, such as 20 by 30 mm
   */
  public static String formatSize(double width, double height, boolean metric) {
    return formatLength(width, metric) + " " + TIMES_SIGN + " " + formatLength(height, metric)
        + unit(metric);
  }

  private static String formatLength(double pixels, boolean metric) {
    double inches = pixels / Constants.PIXELS_PER_INCH;
    // a tenth of a millimetre and a thousandth of an inch are finer than a drill or a file works
    return metric ? new DecimalFormat("0.#").format(inches * 25.4)
        : new DecimalFormat("0.###").format(inches);
  }

  private static String unit(boolean metric) {
    return metric ? " mm" : " in";
  }

  private static void drawLabel(Graphics2D g2d, String label, double x, double y,
      HorizontalAlignment horizontalAlignment, Color color, ComponentState componentState,
      DrawingContext context) {
    if (label == null) {
      return;
    }
    g2d.setFont(context.getProject().getFont());
    if (componentState == ComponentState.SELECTED
        || componentState == ComponentState.DRAGGING) {
      g2d.setColor(AbstractComponent.LABEL_COLOR_SELECTED);
    } else {
      g2d.setColor(context.isOutlineMode() ? context.getTheme().getOutlineColor() : color);
    }
    StringUtils.drawCenteredText(g2d, label, x, y, horizontalAlignment, VerticalAlignment.CENTER);
  }
}
