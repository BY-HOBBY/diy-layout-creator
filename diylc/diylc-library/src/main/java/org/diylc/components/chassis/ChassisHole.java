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
package org.diylc.components.chassis;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

import org.diylc.common.Display;
import org.diylc.components.AbstractTransparentComponent;
import org.diylc.components.HolePainter;
import org.diylc.components.transform.SimpleComponentTransformer;
import org.diylc.core.ComponentState;
import org.diylc.core.DrawingContext;
import org.diylc.core.IDIYComponent;
import org.diylc.core.VisibilityPolicy;
import org.diylc.core.annotations.AiNote;
import org.diylc.core.annotations.BomPolicy;
import org.diylc.core.annotations.ComponentDescriptor;
import org.diylc.core.annotations.EditableProperty;
import org.diylc.core.annotations.PositiveNonZeroMeasureValidator;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;

@AiNote("The single control point is the centre of the hole and 'Diameter' is the drilled size. "
    + "Draw each hole on the Enclosure panel it goes through, inside that panel's outline")
@AiNote("A hole is not conductive and has no terminals, so nothing connects to it")
@ComponentDescriptor(name = "Chassis Hole", category = "Hardware", author = "Branislav Stojkovic",
    description = "Round hole drilled or punched through an enclosure or chassis panel",
    instanceNamePrefix = "Hole", zOrder = IDIYComponent.CHASSIS + 0.1,
    bomPolicy = BomPolicy.NEVER_SHOW, autoEdit = false,
    transformer = SimpleComponentTransformer.class)
public class ChassisHole extends AbstractTransparentComponent<Void> {

  private static final long serialVersionUID = 1L;

  public static Size DIAMETER = new Size(3.0d, SizeUnit.mm);
  public static Color COLOR = Color.black;

  private Size diameter = DIAMETER;
  private Color color = COLOR;
  private Point2D.Double point = new Point2D.Double(0, 0);
  private Display display = Display.VALUE;

  @Override
  public void draw(Graphics2D g2d, ComponentState componentState, DrawingContext context) {
    if (checkPointsClipped(g2d.getClip())) {
      return;
    }
    double holeDiameter = getDiameter().convertToPixels();
    Composite oldComposite = applyAlpha(g2d, componentState);
    HolePainter.drawHole(g2d, point, holeDiameter, color, componentState, context);
    context.getObserver().stopTracking();
    g2d.setComposite(oldComposite);
    HolePainter.drawHoleLabel(g2d,
        HolePainter.getLabel(getDisplay(), getName(), getValueForDisplay()), point, holeDiameter,
        color, componentState, context);
  }

  @Override
  public void drawIcon(Graphics2D g2d, int width, int height) {
    int factor = 32 / width;
    g2d.setColor(LIGHT_METAL_COLOR);
    g2d.fillRect(1 / factor, 1 / factor, width - 2 / factor, height - 2 / factor);
    g2d.setColor(LIGHT_METAL_COLOR.darker());
    g2d.drawRect(1 / factor, 1 / factor, width - 2 / factor, height - 2 / factor);
    HolePainter.drawHoleIcon(g2d, width, height, COLOR);
  }

  @EditableProperty(validatorClass = PositiveNonZeroMeasureValidator.class)
  public Size getDiameter() {
    return diameter;
  }

  public void setDiameter(Size diameter) {
    this.diameter = diameter;
  }

  @EditableProperty(name = "Color")
  public Color getColor() {
    return color;
  }

  public void setColor(Color color) {
    this.color = color;
  }

  @EditableProperty
  public Display getDisplay() {
    if (display == null) {
      display = Display.NONE;
    }
    return display;
  }

  public void setDisplay(Display display) {
    this.display = display;
  }

  @Override
  public String getValueForDisplay() {
    return HolePainter.formatDiameter(getDiameter());
  }

  @Override
  public int getControlPointCount() {
    return 1;
  }

  @Override
  public boolean isControlPointSticky(int index) {
    return true;
  }

  @Override
  public VisibilityPolicy getControlPointVisibilityPolicy(int index) {
    return VisibilityPolicy.NEVER;
  }

  @Override
  public Point2D getControlPoint(int index) {
    return point;
  }

  @Override
  public void setControlPoint(Point2D point, int index) {
    this.point.setLocation(point);
  }

  @Override
  public String getControlPointNodeName(int index) {
    return null;
  }

  @Override
  public Void getValue() {
    return null;
  }

  @Override
  public void setValue(Void value) {}
}
