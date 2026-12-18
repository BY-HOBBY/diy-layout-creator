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

import java.awt.Stroke;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.diylc.common.ObjectCache;
import org.diylc.core.IContinuity;
import org.diylc.core.IDIYComponent;
import org.diylc.core.ILayeredComponent;
import org.diylc.core.Project;
import org.diylc.core.measures.Size;
import org.diylc.core.measures.SizeUnit;
import org.diylc.netlist.ContinuityGraph;
import org.diylc.netlist.NetlistBuilder;

/**
 * The connections the canvas works out from the continuity areas in {@link ComponentAreaIndex}:
 * the continuity areas of the project, its continuity graph, the areas highlighted as connected to
 * a point, and the markers of areas that come close to each other.
 */
public class ContinuityModel {

  private final ComponentAreaIndex areaIndex;
  private final Runnable recordMissingAreas;
  private ContinuityGraph graph;
  private int graphRevision;
  private List<Area> highlightedAreas;
  private List<Area> proximityMarkers;
  private int proximityRevision;

  public ContinuityModel(ComponentAreaIndex areaIndex) {
    this(areaIndex, () -> {
    });
  }

  /**
   * @param recordMissingAreas called before areas are read, to record those of components no
   *        canvas has drawn yet
   */
  public ContinuityModel(ComponentAreaIndex areaIndex, Runnable recordMissingAreas) {
    this.areaIndex = areaIndex;
    this.recordMissingAreas = recordMissingAreas;
  }

  public void clear() {
    highlightedAreas = null;
    graph = null;
    proximityMarkers = null;
  }

  public List<Area> getHighlightedAreas() {
    return highlightedAreas;
  }

  public List<Area> getProximityMarkers() {
    return proximityRevision == areaIndex.getRemovalRevision() ? proximityMarkers : null;
  }

  public void findContinuityAreaAtPoint(Project project, Point2D p) {
    if (graph == null || graphRevision != areaIndex.getRevision()) {
      graph = getContinuityGraph(project);
      graphRevision = areaIndex.getRevision();
    }

    highlightedAreas = graph.findAreasFor(p);
  }

  /**
   * Returns the continuity areas recorded for the components of the specified project, with
   * negative areas subtracted from the positive areas of the components below them.
   *
   * @param project
   * @return
   */
  public List<ContinuityArea> getContinuityAreas(Project project) {
    recordMissingAreas.run();
    // Find all individual continuity areas for all components
    List<ContinuityArea> preliminaryAreas = new ArrayList<ContinuityArea>();
    List<Boolean> checkBreakout = new ArrayList<Boolean>();

    // in z-order rather than the order the areas were recorded in, which changes every time a
    // component is redrawn after an edit; a trace cut only cuts what lies below it
    for (IDIYComponent<?> component : project.getComponents()) {
      ComponentArea a = areaIndex.getComponentArea(component);

      if (a == null) {
        continue;
      }

      int layerId;
      
      if (component instanceof ILayeredComponent) {
        layerId = ((ILayeredComponent)component).getLayerId();
      } else {
        layerId = 0;
      }
      
      Collection<Area> positiveAreas = a.getContinuityPositiveAreas();
      if (positiveAreas != null) {
        for (Area a1 : positiveAreas) {
          // a copy, because negative areas are subtracted from it below and the recorded area must
          // stay whole for when they move
          preliminaryAreas.add(new ContinuityArea(layerId, new Area(a1)));
          checkBreakout.add(false);
        }
      }
      
      Collection<Area> negativeAreas = a.getContinuityNegativeAreas();
      if (negativeAreas != null) {
        for (Area na : negativeAreas) {
          for (int i = 0; i < preliminaryAreas.size(); i++) {
            ContinuityArea a1 = preliminaryAreas.get(i);
            if (a1.getLayerId() == layerId && a1.getArea().intersects(na.getBounds2D())) {
              a1.getArea().subtract(na);
              checkBreakout.set(i, true);
            }
          }
        }
      }
    }

    // Check if we need to break some areas out in case they are interrupted
    List<ContinuityArea> areas = new ArrayList<ContinuityArea>();
    for (int i = 0; i < preliminaryAreas.size(); i++) {
      ContinuityArea a = preliminaryAreas.get(i);
      if (checkBreakout.get(i)) {
        List<Area> breakoutAreas = AreaUtils.tryAreaBreakout(a.getArea());
        if (breakoutAreas.size() == 1) {
          areas.add(a);
        } else {
          areas.addAll(breakoutAreas.stream()
              .map(area -> new ContinuityArea(a.getLayerId(), area))
              .collect(Collectors.toList())); 
        }        
      } else
        areas.add(a);
    }

    return areas;
  }

  public ContinuityGraph getContinuityGraph(Project project) {
    recordMissingAreas.run();
    Set<Connection> connections = new HashSet<Connection>();
    int z = 0;
    for (IDIYComponent<?> c : project.getComponents()) {
      if (areaIndex.getComponentArea(c) == null) {
        continue;
      }
      if (c instanceof IContinuity) {
        for (int i = 0; i < c.getControlPointCount() - 1; i++)
          for (int j = i + 1; j < c.getControlPointCount(); j++)
            if (((IContinuity) c).arePointsConnected(i, j))
              connections.add(new Connection(c.getControlPoint(i), c.getControlPoint(j), z));
      }
      z++;
    }
    
    List<ContinuityArea> areas = getContinuityAreas(project);

    return NetlistBuilder.buildContinuityGraph(areas, connections);
  }

  public List<Area> getContinuityAreaProximity(Project project, float threshold) {
    List<ContinuityArea> continuityAreas = getContinuityAreas(project);
    Stroke s = ObjectCache.getInstance().fetchBasicStroke(threshold - 1); // value eyeballed for
                                                                          // approx good results

    List<Area> areas =
        new ArrayList<>(continuityAreas.stream().map(ContinuityArea::getArea).toList());
    AreaUtils.crunchAreas(areas, null);

    List<Area> expanded = areas.parallelStream()
        .map((a) -> new Area(s.createStrokedShape(a))).toList();

    List<Area> intersections = new ArrayList<Area>();
    for (int i = 0; i < expanded.size() - 1; i++) {
      for (int j = i + 1; j < expanded.size(); j++) {
        Area first = new Area(expanded.get(i));
        Area second = expanded.get(j);
        first.intersect(second);
        if (!first.isEmpty())
          intersections.add(first);
      }
    }

    AreaUtils.crunchAreas(intersections, null);
    double minSize = new Size(1d, SizeUnit.cm).convertToPixels();

    List<Area> shapes = new ArrayList<Area>();
    for (Area a : intersections) {
      Rectangle2D bounds2d = a.getBounds2D();
      if (bounds2d.getWidth() < minSize)
        bounds2d = new Rectangle2D.Double(bounds2d.getCenterX() - minSize / 2, bounds2d.getY(),
            minSize, bounds2d.getHeight());
      if (bounds2d.getHeight() < minSize)
        bounds2d = new Rectangle2D.Double(bounds2d.getX(), bounds2d.getCenterY() - minSize / 2,
            bounds2d.getWidth(), minSize);

      shapes.add(new Area(new Ellipse2D.Double(bounds2d.getX(), bounds2d.getY(),
          bounds2d.getWidth(), bounds2d.getHeight())));
    }

    // AreaUtils.crunchAreas(shapes, null);

    this.proximityMarkers = shapes;
    this.proximityRevision = areaIndex.getRemovalRevision();

    return shapes;
  }
}
