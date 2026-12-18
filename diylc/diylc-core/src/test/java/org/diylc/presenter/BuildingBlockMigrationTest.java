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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.diylc.appframework.simplemq.MessageDispatcher;
import org.diylc.common.EventType;
import org.diylc.common.Favorite;
import org.diylc.common.Favorite.FavoriteType;
import org.diylc.common.IBlockProcessor;
import org.diylc.common.IPlugInPort;
import org.diylc.core.IDIYComponent;
import org.diylc.serialization.ProjectFileManager;
import org.diylc.testcomponents.TwoPointTestComponent;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Covers {@link BuildingBlockManager#migrateConfigBlocks()}, which moves the blocks an earlier
 * version kept in the configuration into the blocks folder.
 */
public class BuildingBlockMigrationTest {

  @Rule
  public TemporaryFolder folder = new TemporaryFolder();

  private MapConfigurationManager configManager;
  private BuildingBlockManager manager;

  @Before
  public void setUp() {
    configManager = new MapConfigurationManager();
    manager = new BuildingBlockManager(configManager,
        new ProjectFileManager(new MessageDispatcher<EventType>(true)), new InstantiationManager(),
        null, folder.getRoot());
  }

  @Test
  public void everyBlockIsWrittenAndTheConfigurationCleared() {
    configBlocks("Preamp", "Tone Stack");

    manager.migrateConfigBlocks();

    assertEquals(Arrays.asList("Preamp", "Tone Stack"), manager.getBlockNames());
    assertTrue(manager.getBlockFile("Preamp").isFile());
    assertTrue(manager.getBlockFile("Tone Stack").isFile());
    assertNull(configManager.readObject(IBlockProcessor.BLOCKS_KEY, null));
  }

  @Test
  public void renamedBlockIsRenamedInTheRecentListFavoritesAndShortcuts() {
    configBlocks("Amp/Pre", "Kept");
    List<String> recent = new ArrayList<String>(Arrays.asList(
        IBlockProcessor.BLOCK_PREFIX + "Amp/Pre", IBlockProcessor.BLOCK_PREFIX + "Kept"));
    configManager.writeValue(IPlugInPort.RECENT_COMPONENTS_KEY, recent);
    List<Favorite> favorites =
        new ArrayList<Favorite>(Arrays.asList(new Favorite(FavoriteType.Block, "Amp/Pre")));
    configManager.writeValue(IPlugInPort.FAVORITES_KEY, favorites);
    Map<String, String> shortcuts = new HashMap<String, String>();
    shortcuts.put("F1", IBlockProcessor.BLOCK_PREFIX + "Amp/Pre");
    shortcuts.put("F2", "org.diylc.components.SomeComponent");
    configManager.writeValue(IPlugInPort.COMPONENT_SHORTCUT_KEY, shortcuts);

    manager.migrateConfigBlocks();

    assertEquals(Arrays.asList("Amp-Pre", "Kept"), manager.getBlockNames());
    assertEquals(Arrays.asList(IBlockProcessor.BLOCK_PREFIX + "Amp-Pre",
        IBlockProcessor.BLOCK_PREFIX + "Kept"), recent);
    assertEquals(new Favorite(FavoriteType.Block, "Amp-Pre"), favorites.get(0));
    assertEquals(IBlockProcessor.BLOCK_PREFIX + "Amp-Pre", shortcuts.get("F1"));
    assertEquals("org.diylc.components.SomeComponent", shortcuts.get("F2"));
  }

  @Test
  public void namesThatClashOnceMadeSafeAreNumbered() throws Exception {
    folder.newFile("a-b.diy");
    manager.scanBlocks();
    configBlocks("A/B", "A:B");

    manager.migrateConfigBlocks();

    assertEquals(Arrays.asList("A-B (2)", "A-B (3)", "a-b"), manager.getBlockNames());
  }

  @Test
  public void failedWriteLeavesTheConfigurationForTheNextStart() throws Exception {
    configBlocks("First", "Second");
    // a folder in the way of the temporary file makes the second write fail
    folder.newFolder("Second.diy.temp");

    manager.migrateConfigBlocks();

    assertTrue(manager.getBlockNames().isEmpty());
    assertFalse(manager.getBlockFile("First").exists());
    assertEquals(2, configBlocksLeft());
  }

  private void configBlocks(String... names) {
    Map<String, List<IDIYComponent<?>>> blocks = new HashMap<String, List<IDIYComponent<?>>>();
    for (String name : names) {
      blocks.put(name, new ArrayList<IDIYComponent<?>>(Arrays.asList(new TwoPointTestComponent(
          "R1", new Point2D.Double(0, 0), new Point2D.Double(10, 0)))));
    }
    configManager.writeValue(IBlockProcessor.BLOCKS_KEY, blocks);
  }

  @SuppressWarnings("unchecked")
  private int configBlocksLeft() {
    return ((Map<String, ?>) configManager.readObject(IBlockProcessor.BLOCKS_KEY, null)).size();
  }
}
