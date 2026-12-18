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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.geom.Area;
import java.util.List;

import org.diylc.core.ComponentState;
import org.diylc.core.Project;
import org.diylc.testcomponents.OnePointTestComponent;
import org.junit.Test;

/**
 * Covers what {@link ComponentAreaIndex} tells {@link ContinuityModel} about its changes: recording
 * an area makes the continuity graph stale, and removing one also drops the proximity markers.
 */
public class ComponentAreaIndexTest {

  private final ComponentAreaIndex areaIndex = new ComponentAreaIndex();
  private final OnePointTestComponent component = new OnePointTestComponent();

  @Test
  public void componentIsRecordedAgainOnlyInAnotherState() {
    assertTrue(areaIndex.needsRecording(component, ComponentState.NORMAL));

    areaIndex.record(component, ComponentState.NORMAL, new ComponentArea());

    assertFalse(areaIndex.needsRecording(component, ComponentState.NORMAL));
    assertTrue(areaIndex.needsRecording(component, ComponentState.SELECTED));
  }

  @Test
  public void componentThatDrewNothingCountsAsRecorded() {
    areaIndex.record(component, ComponentState.NORMAL, new ComponentArea());
    areaIndex.record(component, ComponentState.SELECTED, null);

    assertTrue(areaIndex.isRecorded(component));
    assertNull(areaIndex.getComponentArea(component));
    assertFalse(areaIndex.needsRecording(component, ComponentState.SELECTED));
  }

  @Test
  public void recordingKeepsTheRemovalRevision() {
    int revision = areaIndex.getRevision();
    int removalRevision = areaIndex.getRemovalRevision();

    areaIndex.record(component, ComponentState.NORMAL, new ComponentArea());

    assertNotEquals(revision, areaIndex.getRevision());
    assertEquals(removalRevision, areaIndex.getRemovalRevision());
  }

  @Test
  public void invalidatingAndClearingChangeBothRevisions() {
    areaIndex.record(component, ComponentState.NORMAL, new ComponentArea());
    int removalRevision = areaIndex.getRemovalRevision();

    areaIndex.invalidateComponent(component);

    assertNull(areaIndex.getComponentArea(component));
    assertNotEquals(removalRevision, areaIndex.getRemovalRevision());

    removalRevision = areaIndex.getRemovalRevision();
    areaIndex.clear();

    assertNotEquals(removalRevision, areaIndex.getRemovalRevision());
  }

  @Test
  public void proximityMarkersLastUntilAnAreaIsRemoved() {
    ContinuityModel continuityModel = new ContinuityModel(areaIndex);
    continuityModel.getContinuityAreaProximity(new Project(), 10f);
    List<Area> markers = continuityModel.getProximityMarkers();

    areaIndex.record(component, ComponentState.NORMAL, new ComponentArea());
    assertEquals(markers, continuityModel.getProximityMarkers());

    areaIndex.invalidateComponent(component);
    assertNull(continuityModel.getProximityMarkers());
  }
}
