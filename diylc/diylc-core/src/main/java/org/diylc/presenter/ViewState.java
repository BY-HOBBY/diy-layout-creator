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

import org.apache.log4j.Logger;
import org.diylc.appframework.miscutils.IConfigurationManager;
import org.diylc.appframework.simplemq.MessageDispatcher;

import org.diylc.common.EventType;
import org.diylc.common.IPlugInPort;
import org.diylc.core.Theme;
import org.diylc.utils.Constants;

/**
 * How the canvas is viewed: its zoom level and theme. Changes are announced to the plugins, and the
 * theme is remembered in the configuration.
 */
public class ViewState {

  private static final Logger LOG = Logger.getLogger(ViewState.class);

  private final MessageDispatcher<EventType> messageDispatcher;
  private final IConfigurationManager<?> configManager;
  private double zoomLevel = 1d;
  private Theme theme;

  public ViewState(MessageDispatcher<EventType> messageDispatcher,
      IConfigurationManager<?> configManager) {
    this.messageDispatcher = messageDispatcher;
    this.configManager = configManager;
    try {
      this.theme = (Theme) configManager.readObject(IPlugInPort.THEME_KEY, Constants.DEFAULT_THEME);
    } catch (Exception e) {
      LOG.error("Error loading theme", e);
      this.theme = Constants.DEFAULT_THEME;
      // replace bad value with default
      configManager.writeValue(IPlugInPort.THEME_KEY, Constants.DEFAULT_THEME);
    }
  }

  public double getZoomLevel() {
    return zoomLevel;
  }

  public void setZoomLevel(double zoomLevel) {
    this.zoomLevel = zoomLevel;
    fireZoomChanged();
  }

  public void fireZoomChanged() {
    messageDispatcher.dispatchMessage(EventType.ZOOM_CHANGED, zoomLevel);
    messageDispatcher.dispatchMessage(EventType.REPAINT);
  }

  public Theme getTheme() {
    return theme;
  }

  public void setTheme(Theme theme) {
    this.theme = theme;
    configManager.writeValue(IPlugInPort.THEME_KEY, theme);
    messageDispatcher.dispatchMessage(EventType.REPAINT);
  }

  public RenderSettings getRenderSettings() {
    return new RenderSettings(zoomLevel, theme,
        configManager.readBoolean(IPlugInPort.HI_QUALITY_RENDER_KEY, false),
        configManager.readBoolean(IPlugInPort.METRIC_KEY, true));
  }
}
