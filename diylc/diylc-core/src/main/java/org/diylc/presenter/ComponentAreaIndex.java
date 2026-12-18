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

import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.diylc.core.ComponentState;
import org.diylc.core.IBoard;
import org.diylc.core.IDIYComponent;
import org.diylc.core.Project;

/**
 * Where each component of the open project was last drawn on the canvas: the outline that can be
 * clicked and the continuity areas, recorded while the canvas paints, together with the state the
 * component was drawn in. Hit-testing reads it, and {@link ContinuityModel} builds the connections
 * from it.
 */
public class ComponentAreaIndex {

  private final Map<IDIYComponent<?>, ComponentArea> areas =
      new LinkedHashMap<IDIYComponent<?>, ComponentArea>();
  private final Map<IDIYComponent<?>, ComponentState> lastDrawnStates =
      new HashMap<IDIYComponent<?>, ComponentState>();
  // counted apart, because recording an area makes the continuity graph stale while the proximity
  // markers only go when areas are removed
  private int revision;
  private int removalRevision;

  /**
   * @return whether the component has to be recorded when drawn in the state, because it was
   *         changed or drawn in another state since it was last recorded
   */
  public boolean needsRecording(IDIYComponent<?> component, ComponentState state) {
    return lastDrawnStates.get(component) != state;
  }

  /**
   * @param area the area the component drew, or null when it drew nothing that can be clicked;
   *        the component still counts as recorded, so that it is not drawn again for nothing
   */
  public void record(IDIYComponent<?> component, ComponentState state, ComponentArea area) {
    if (area == null) {
      areas.remove(component);
    } else {
      areas.put(component, area);
    }
    lastDrawnStates.put(component, state);
    revision++;
  }

  /**
   * @return whether the component has been recorded in any state since it last changed
   */
  public boolean isRecorded(IDIYComponent<?> component) {
    return lastDrawnStates.containsKey(component);
  }

  public ComponentArea getComponentArea(IDIYComponent<?> component) {
    return areas.get(component);
  }

  public Collection<ComponentArea> getAreas() {
    return areas.values();
  }

  public void invalidateComponent(IDIYComponent<?> component) {
    areas.remove(component);
    lastDrawnStates.remove(component);
    revision++;
    removalRevision++;
  }

  public void clear() {
    areas.clear();
    lastDrawnStates.clear();
    revision++;
    removalRevision++;
  }

  int getRevision() {
    return revision;
  }

  int getRemovalRevision() {
    return removalRevision;
  }

  public List<IDIYComponent<?>> findComponentsAt(Point2D point, Project project) {
    List<IDIYComponent<?>> components = new ArrayList<IDIYComponent<?>>();
    for (int i = 0; i < project.getComponents().size(); i++) {
      ComponentArea area = areas.get(project.getComponents().get(i));
      // the bounds rule most components out without merging their outline into an area
      if (area != null && area.getOutlineBounds().contains(point)
          && area.getOutlineArea().contains(point)) {
        components.add(0, project.getComponents().get(i));
      }
    }
    return components;
  }

  /**
   * Finds the components that the underside mirror of a board shows at the specified point and that
   * can be edited through it, top first, or none when the point is not in a mirror. The board
   * itself is left out (see {@link UndersideMirror#isEditableThrough}).
   *
   * @param point
   * @param project
   * @return
   */
  public List<IDIYComponent<?>> findMirroredComponentsAt(Point2D point, Project project) {
    List<IDIYComponent<?>> components = new ArrayList<IDIYComponent<?>>();
    for (IBoard board : UndersideMirror.findBoardsMirroredAt(project, point)) {
      for (IDIYComponent<?> component : findMirroredComponentsAt(point, project, board)) {
        if (!components.contains(component)) {
          components.add(component);
        }
      }
    }
    return components;
  }

  /**
   * Finds the components that the underside mirror of the specified board shows at the specified
   * point, other than the board itself, top first, or none when the point is not in that mirror.
   *
   * @param point
   * @param project
   * @param board
   * @return
   */
  public List<IDIYComponent<?>> findMirroredComponentsAt(Point2D point, Project project,
      IBoard board) {
    List<IDIYComponent<?>> components = new ArrayList<IDIYComponent<?>>();
    AffineTransform mirrorTx = UndersideMirror.createTransform(board);
    if (mirrorTx == null || !UndersideMirror.getMirrorRegion(board).contains(point)) {
      return components;
    }
    for (IDIYComponent<?> component : findComponentsAt(mirrorTx.transform(point, null), project)) {
      if (UndersideMirror.isEditableThrough(board, component)) {
        components.add(component);
      }
    }
    return components;
  }
}
