/*
 *
 *  * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by
 *  * the European Commission - subsequent versions of the EUPL (the "Licence");
 *  * You may not use this work except in compliance with the Licence.
 *  * You may obtain a copy of the Licence at:
 *  *
 *  *   https://joinup.ec.europa.eu/software/page/eupl
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the Licence is distributed on an "AS IS" basis,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the Licence for the specific language governing permissions and
 *  * limitations under the Licence.
 *  *
 *
 */

package org.entur.netex.gtfs.export.util;

import java.util.regex.Pattern;

/**
 * Normalizes text for GTFS, which forbids tabs and line breaks in field values.
 * OneBusAway does not quote line breaks, so one would split the CSV record.
 */
public final class GtfsTextUtil {

  /** Line breaks and tabs, with the spaces around them. */
  private static final Pattern LINE_BREAKS_AND_TABS = Pattern.compile(
    " *[\\r\\n\\t\\u000B\\f\\u0085\\u2028\\u2029][ \\r\\n\\t\\u000B\\f\\u0085\\u2028\\u2029]*"
  );

  private GtfsTextUtil() {}

  /**
   * Replace each run of line breaks and tabs, with the spaces around it, by one space, then strip.
   *
   * @return the normalized text, possibly empty, or null if the value is null
   */
  public static String normalize(String value) {
    if (value == null) {
      return null;
    }
    return LINE_BREAKS_AND_TABS.matcher(value).replaceAll(" ").strip();
  }
}
