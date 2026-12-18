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
package org.diylc.filter;

import org.diylc.core.IDIYComponent;
import org.diylc.presenter.ComponentProcessor;

/**
 * Keeps the components on one layer, such as {@link IDIYComponent#CHASSIS}, read from their
 * z-order the same way the layer menu reads it, so a composite is on the layer of its lowest part.
 *
 * @author Branislav Stojkovic
 */
public class LayerFilter implements IComponentFilter {

  private int layer;

  public LayerFilter(int layer) {
    super();
    this.layer = layer;
  }

  @Override
  public boolean testComponent(IDIYComponent<?> component) {
    return Math.round(ComponentProcessor.getInstance().getZOrder(component)) == layer;
  }
}
