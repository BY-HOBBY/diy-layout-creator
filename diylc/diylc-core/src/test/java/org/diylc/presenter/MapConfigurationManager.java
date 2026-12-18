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

import java.util.HashMap;
import java.util.Map;

import org.diylc.appframework.miscutils.IConfigListener;
import org.diylc.appframework.miscutils.IConfigurationManager;

/**
 * Configuration kept in a map, so that tests can read back exactly what was written.
 */
class MapConfigurationManager implements IConfigurationManager<Object> {

  private final Map<String, Object> values = new HashMap<String, Object>();

  @Override
  public void addConfigListener(String key, IConfigListener listener) {}

  @Override
  public boolean readBoolean(String key, boolean defaultValue) {
    return (Boolean) readObject(key, defaultValue);
  }

  @Override
  public String readString(String key, String defaultValue) {
    return (String) readObject(key, defaultValue);
  }

  @Override
  public int readInt(String key, int defaultValue) {
    return (Integer) readObject(key, defaultValue);
  }

  @Override
  public float readFloat(String key, float defaultValue) {
    return (Float) readObject(key, defaultValue);
  }

  @Override
  public double readDouble(String key, double defaultValue) {
    return (Double) readObject(key, defaultValue);
  }

  @Override
  public Object readObject(String key, Object defaultValue) {
    return values.containsKey(key) ? values.get(key) : defaultValue;
  }

  @Override
  public void writeValue(String key, Object value) {
    values.put(key, value);
  }

  @Override
  public Object getSerializer() {
    return null;
  }

  @Override
  public void initialize(String appName) {}
}
