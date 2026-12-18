/*
 * 
 * DIY Layout Creator (DIYLC). Copyright (c) 2009-2025 held jointly by the individual authors.
 * 
 * This file is part of DIYLC.
 * 
 * DIYLC is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 * 
 * DIYLC is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with DIYLC. If not, see
 * <http://www.gnu.org/licenses/>.
 */
package org.diylc.components.chassis;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

import org.diylc.common.Display;
import org.diylc.common.ObjectCache;
import org.diylc.components.HolePainter;
import org.diylc.components.shapes.AbstractShape;
import org.diylc.components.transform.SimpleComponentTransformer;
import org.diylc.core.ComponentState;
import org.diylc.core.DrawingContext;
import org.diylc.core.IDIYComponent;
import org.diylc.core.annotations.AiNote;
import org.diylc.core.annotations.BomPolicy;
import org.diylc.core.annotations.ComponentDescriptor;
import org.diylc.core.annotations.EditableProperty;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;
import org.diylc.utils.Constants;

@AiNote("The two control points are opposite corners of the cutout")
@ComponentDescriptor(name = "Rectangular Cutout", author = "Branislav Stojkovic", category = "Hardware",
    instanceNamePrefix = "RECTC", description = "Rectangular chassis cutout, with or without rounded edges",
    zOrder = IDIYComponent.CHASSIS + 0.1, bomPolicy = BomPolicy.NEVER_SHOW, autoEdit = false,
    transformer = SimpleComponentTransformer.class)
public class RectangularCutout extends AbstractShape {

  private static final long serialVersionUID = 1L;

  protected Size edgeRadius = new Size(0d, SizeUnit.mm);
  private Display display = Display.VALUE;

  public RectangularCutout() {
    this.borderColor = LIGHT_METAL_COLOR.darker();
  }

  @Override
  public void draw(Graphics2D g2d, ComponentState componentState, DrawingContext context) {
    g2d.setStroke(ObjectCache.getInstance().fetchBasicStroke((int) borderThickness.convertToPixels()));
    int radius = (int) edgeRadius.convertToPixels();
    if (componentState != ComponentState.DRAGGING) {
      Composite oldComposite = applyAlpha(g2d, componentState);
      // in outline mode the fill is invisible, but it still marks the area that can be clicked
      g2d.setColor(context.isOutlineMode() ? Constants.TRANSPARENT_COLOR : color);
      g2d.fillRoundRect((int) Math.round(firstPoint.getX()), (int) Math.round(firstPoint.getY()), (int)(secondPoint.getX() - firstPoint.getX()), (int)(secondPoint.getY() - firstPoint.getY()), radius,
          radius);
      g2d.setComposite(oldComposite);
    }
    // Do not track any changes that follow because the whole rect has been
    // tracked so far.
    context.getObserver().stopTracking();
    if (componentState == ComponentState.SELECTED || componentState == ComponentState.DRAGGING) {
      g2d.setColor(SELECTION_COLOR);
    } else {
      g2d.setColor(context.isOutlineMode() ? context.getTheme().getOutlineColor() : borderColor);
    }
    g2d.drawRoundRect((int) Math.round(firstPoint.getX()), (int) Math.round(firstPoint.getY()), (int)(secondPoint.getX() - firstPoint.getX()), (int)(secondPoint.getY() - firstPoint.getY()), radius,
        radius);
    HolePainter.drawCutoutLabel(g2d,
        HolePainter.getLabel(getDisplay(), getName(), getSize(context.isMetric())),
        new Point2D.Double((firstPoint.getX() + secondPoint.getX()) / 2,
            (firstPoint.getY() + secondPoint.getY()) / 2),
        LABEL_COLOR, componentState, context);
  }

  @EditableProperty(name = "Radius")
  public Size getEdgeRadius() {
    return edgeRadius;
  }

  public void setEdgeRadius(Size edgeRadius) {
    this.edgeRadius = edgeRadius;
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
    return getSize(true);
  }

  private String getSize(boolean metric) {
    return HolePainter.formatSize(secondPoint.getX() - firstPoint.getX(),
        secondPoint.getY() - firstPoint.getY(), metric);
  }

  @Override
  public void drawIcon(Graphics2D g2d, int width, int height) {
    int factor = 32 / width;
    g2d.setColor(COLOR);
    g2d.fillRect(2 / factor, 4 / factor, width - 4 / factor, height - 8 / factor);
    g2d.setColor(LIGHT_METAL_COLOR.darker());
    g2d.drawRect(2 / factor, 4 / factor, width - 4 / factor, height - 8 / factor);
  }
}
