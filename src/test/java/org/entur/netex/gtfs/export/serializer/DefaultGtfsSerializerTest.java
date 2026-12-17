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

package org.entur.netex.gtfs.export.serializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import org.onebusaway.gtfs.impl.GtfsRelationalDaoImpl;
import org.onebusaway.gtfs.model.Agency;
import org.onebusaway.gtfs.model.AgencyAndId;
import org.onebusaway.gtfs.model.Route;
import org.onebusaway.gtfs.model.Stop;
import org.onebusaway.gtfs.model.StopTime;
import org.onebusaway.gtfs.model.Trip;

class DefaultGtfsSerializerTest {

  private static final String AGENCY_ID = "ENT";

  /** OneBusAway does not quote line breaks: they would split the record. */
  @Test
  void testLineBreaksInTextFieldsDoNotSplitRecords() throws IOException {
    GtfsRelationalDaoImpl gtfsDao = new GtfsRelationalDaoImpl();

    Agency agency = new Agency();
    agency.setId(AGENCY_ID);
    agency.setName("Entur\n");
    agency.setUrl("https://entur.no\n");
    agency.setTimezone("Europe/Oslo");
    gtfsDao.saveEntity(agency);

    Route route = new Route();
    route.setId(new AgencyAndId(AGENCY_ID, "ENT:Line:1"));
    route.setAgency(agency);
    route.setShortName("1");
    route.setLongName("Sortland -\nHolmstad");
    route.setType(3);
    gtfsDao.saveEntity(route);

    Trip trip = new Trip();
    trip.setId(new AgencyAndId(AGENCY_ID, "ENT:ServiceJourney:1"));
    trip.setRoute(route);
    trip.setServiceId(new AgencyAndId(AGENCY_ID, "ENT:DayType:1"));
    trip.setTripHeadsign("Holmstad skole\r\n");
    gtfsDao.saveEntity(trip);

    Stop stop = new Stop();
    stop.setId(new AgencyAndId(AGENCY_ID, "NSR:Quay:84939"));
    stop.setName("Holmstad\nskole");
    stop.setLat(68.7);
    stop.setLon(15.4);
    gtfsDao.saveEntity(stop);

    StopTime stopTime = new StopTime();
    stopTime.setTrip(trip);
    stopTime.setStop(stop);
    stopTime.setArrivalTime(45000);
    stopTime.setDepartureTime(45000);
    stopTime.setStopSequence(7);
    stopTime.setStopHeadsign("Sortland via Holmstad skole\n");
    stopTime.setShapeDistTraveled(6292.0);
    gtfsDao.saveEntity(stopTime);

    Map<String, List<String>> files = readZip(
      new DefaultGtfsSerializer().writeGtfs(gtfsDao)
    );

    assertSingleRecordContaining(files, "agency.txt", "https://entur.no");
    assertSingleRecordContaining(files, "routes.txt", "Sortland - Holmstad");
    assertSingleRecordContaining(files, "trips.txt", "Holmstad skole");
    assertSingleRecordContaining(files, "stops.txt", "Holmstad skole");
    assertSingleRecordContaining(
      files,
      "stop_times.txt",
      "Sortland via Holmstad skole"
    );
  }

  private static void assertSingleRecordContaining(
    Map<String, List<String>> files,
    String fileName,
    String expected
  ) {
    List<String> lines = files.get(fileName);
    assertEquals(2, lines.size(), fileName + ": " + lines);
    assertTrue(
      lines.get(1).contains(expected),
      fileName + ": " + lines.get(1) + " does not contain " + expected
    );
  }

  private static Map<String, List<String>> readZip(InputStream gtfs)
    throws IOException {
    Map<String, List<String>> files = new HashMap<>();
    try (ZipInputStream zipInputStream = new ZipInputStream(gtfs)) {
      ZipEntry entry;
      while ((entry = zipInputStream.getNextEntry()) != null) {
        String content = new String(
          zipInputStream.readAllBytes(),
          StandardCharsets.UTF_8
        );
        files.put(entry.getName(), content.lines().toList());
      }
    }
    return files;
  }
}
