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

import org.diylc.core.Theme;
import org.diylc.utils.Constants;

/**
 * The settings a drawing is made with that come from the view and the configuration rather than
 * from its draw options.
 *
 * @param zoomLevel the canvas zoom, applied when the draw options ask for zoom
 * @param theme the canvas theme, used unless the draw options ask for the light theme
 * @param hiQuality whether components spend extra effort on detail
 * @param metric whether sizes a component works out for itself are shown in metric units
 * @author Branislav Stojkovic
 */
public record RenderSettings(double zoomLevel, Theme theme, boolean hiQuality, boolean metric) {

  public static RenderSettings defaults() {
    return new RenderSettings(1d, Constants.DEFAULT_THEME, false, true);
  }
}
