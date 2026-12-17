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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class GtfsTextUtilTest {

  @Test
  void testNull() {
    assertNull(GtfsTextUtil.normalize(null));
  }

  @Test
  void testTrailingLineBreakIsRemoved() {
    // NOR:DestinationDisplay:1579 in production, December 2026
    assertEquals(
      "Sortland via Holmstad skole",
      GtfsTextUtil.normalize("Sortland via Holmstad skole\n")
    );
  }

  @Test
  void testLineBreaksAndTabsBecomeOneSpace() {
    // internal double spaces are kept
    assertEquals(
      "Oslo S  sentral stasjon",
      GtfsTextUtil.normalize(" Oslo \r\n\t S  sentral\u2028stasjon ")
    );
  }

  @Test
  void testOnlyLineBreaksAndTabsGivesEmpty() {
    assertEquals("", GtfsTextUtil.normalize(" \r\n\t "));
  }
}
