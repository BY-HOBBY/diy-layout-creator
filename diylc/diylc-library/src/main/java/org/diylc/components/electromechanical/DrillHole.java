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
package org.diylc.components.electromechanical;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import com.bancika.gerberwriter.GerberFunctions;

import org.diylc.common.Display;
import org.diylc.components.AbstractTransparentComponent;
import org.diylc.components.HolePainter;
import org.diylc.components.transform.SimpleComponentTransformer;
import org.diylc.core.ComponentState;
import org.diylc.core.DrawingContext;
import org.diylc.core.IDIYComponent;
import org.diylc.core.VisibilityPolicy;
import org.diylc.core.annotations.AiNote;
import org.diylc.core.annotations.AiNote.Scope;
import org.diylc.core.annotations.BomPolicy;
import org.diylc.core.annotations.ComponentDescriptor;
import org.diylc.core.annotations.EditableProperty;
import org.diylc.core.annotations.KeywordPolicy;
import org.diylc.core.annotations.PositiveNonZeroMeasureValidator;
import org.diylc.core.gerber.GerberLayer;
import org.diylc.core.gerber.IGerberComponentCustom;
import org.diylc.core.gerber.IGerberDrawingObserver;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;

@AiNote(value = "Use for the mounting holes of a PCB such as a Blank Board; for the holes in an "
    + "Enclosure use Chassis Hole", scope = Scope.SELECTION)
@AiNote("The single control point is the centre of the hole and 'Diameter' is the drilled size, "
    + "e.g. 3.2mm for an M3 mounting screw. Place mounting holes inside the board, typically one "
    + "near each corner and clear of the components and traces")
@AiNote("A hole is not conductive and has no terminals, so nothing connects to it; on a PCB it is "
    + "exported as a non-plated drill")
@ComponentDescriptor(name = "PCB Drill Hole", category = "Boards", author = "Branislav Stojkovic",
    description = "Drill hole marker for a PCB, exported to the Gerber drill file",
    instanceNamePrefix = "Hole", zOrder = IDIYComponent.BOARD + 0.1,
    bomPolicy = BomPolicy.NEVER_SHOW, keywordPolicy = KeywordPolicy.SHOW_TAG, keywordTag = "PCB",
    transformer = SimpleComponentTransformer.class)
public class DrillHole extends AbstractTransparentComponent<Void>
    implements IGerberComponentCustom {

  private static final long serialVersionUID = 1L;

  public static Size DIAMETER = new Size(3.0d, SizeUnit.mm);
  public static Color COLOR = Color.black;

  private Size diameter = DIAMETER;
  private Color color = COLOR;
  private Point2D.Double point = new Point2D.Double(0, 0);
  private Display display = Display.VALUE;

  @Override
  public void draw(Graphics2D g2d, ComponentState componentState, DrawingContext context,
      IGerberDrawingObserver gerberDrawingObserver) {
    if (checkPointsClipped(g2d.getClip())) {
      return;
    }
    double holeDiameter = getDiameter().convertToPixels();

    if (gerberDrawingObserver != null) {
      gerberDrawingObserver.startGerberOutput(GerberLayer.DrillNonPlated,
          GerberFunctions.COMPONENT_DRILL, false);
    }

    Composite oldComposite = applyAlpha(g2d, componentState);
    HolePainter.drawHole(g2d, point, holeDiameter, color, componentState, context);
    context.getObserver().stopTracking();

    if (gerberDrawingObserver != null) {
      gerberDrawingObserver.stopGerberOutput();
    }

    g2d.setComposite(oldComposite);

    // the drill file takes shapes only
    if (gerberDrawingObserver == null) {
      HolePainter.drawHoleLabel(g2d,
          HolePainter.getLabel(getDisplay(), getName(), getValueForDisplay()), point,
          holeDiameter, color, componentState, context);
    }
  }

  @Override
  public void draw(Graphics2D g2d, ComponentState componentState, DrawingContext context) {
    this.draw(g2d, componentState, context, null);
  }

  @Override
  public void drawIcon(Graphics2D g2d, int width, int height) {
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
  public String getName() {
    return super.getName();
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
  public Void getValue() {
    return null;
  }

  @Override
  public String getControlPointNodeName(int index) {
    return null;
  }

  @Override
  public void setValue(Void value) {}

  @Override
  public Rectangle2D getCachingBounds() {
    double diameter = getDiameter().convertToPixels();
    return new Rectangle2D.Double(point.getX() - diameter, point.getY() - diameter, 
        diameter * 2, diameter * 2);
  }
} 
