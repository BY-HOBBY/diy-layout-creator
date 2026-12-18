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

import java.awt.geom.AffineTransform;

import org.diylc.core.IDIYComponent;

/**
 * A filter that also mirrors some of the components it keeps, each in place, such as a chassis
 * drawn from the inside that is printed as seen from the outside. Text the mirrored components
 * draw is flipped back so that it still reads left to right.
 *
 * @author Branislav Stojkovic
 */
public interface IMirroringFilter extends IComponentFilter {

  /**
   * @return the transform, in drawing coordinates, that mirrors the component, or null to draw it
   *         as it is
   */
  AffineTransform getMirror(IDIYComponent<?> component);
}
