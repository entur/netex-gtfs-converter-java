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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.entur.netex.gtfs.export.util.GtfsTextUtil;
import org.onebusaway.csv_entities.schema.EntitySchema;
import org.onebusaway.csv_entities.schema.FieldMapping;
import org.onebusaway.gtfs.model.Agency;
import org.onebusaway.gtfs.model.FeedInfo;
import org.onebusaway.gtfs.model.Route;
import org.onebusaway.gtfs.model.Stop;
import org.onebusaway.gtfs.model.StopTime;
import org.onebusaway.gtfs.model.Trip;
import org.onebusaway.gtfs.serialization.GtfsWriter;

/**
 * GTFSWriter that ignores specific GTFS fields and normalizes free-text fields with
 * {@link GtfsTextUtil#normalize(String)}.
 */
public class FilteredFieldsGtfsWriter extends GtfsWriter {

  private final Map<Class<?>, Collection<String>> filteredFields;

  public FilteredFieldsGtfsWriter(
    Map<Class<?>, Collection<String>> filteredFields
  ) {
    this.filteredFields = filteredFields;
  }

  @Override
  public void excludeOptionalAndMissingFields(
    Class<?> entityType,
    Iterable<Object> entities
  ) {
    super.excludeOptionalAndMissingFields(entityType, entities);

    filteredFields.forEach((key, value) -> {
      EntitySchema entitySchema = this.getEntitySchemaFactory().getSchema(key);
      removeFields(entitySchema, value);
    });
  }

  @Override
  public void handleEntity(Object entity) {
    normalizeTextFields(entity);
    super.handleEntity(entity);
  }

  private static void normalizeTextFields(Object entity) {
    switch (entity) {
      case Agency agency -> {
        normalize(agency::getName, agency::setName);
        normalize(agency::getUrl, agency::setUrl);
        normalize(agency::getPhone, agency::setPhone);
        normalize(agency::getFareUrl, agency::setFareUrl);
        normalize(agency::getEmail, agency::setEmail);
      }
      case Route route -> {
        normalize(route::getShortName, route::setShortName);
        normalize(route::getLongName, route::setLongName);
        normalize(route::getDesc, route::setDesc);
        normalize(route::getUrl, route::setUrl);
      }
      case Stop stop -> {
        normalize(stop::getCode, stop::setCode);
        normalize(stop::getName, stop::setName);
        normalize(stop::getDesc, stop::setDesc);
        normalize(stop::getUrl, stop::setUrl);
        normalize(stop::getPlatformCode, stop::setPlatformCode);
      }
      case Trip trip -> {
        normalize(trip::getTripShortName, trip::setTripShortName);
        normalize(trip::getTripHeadsign, trip::setTripHeadsign);
      }
      case StopTime stopTime -> normalize(
        stopTime::getStopHeadsign,
        stopTime::setStopHeadsign
      );
      case FeedInfo feedInfo -> {
        normalize(feedInfo::getPublisherName, feedInfo::setPublisherName);
        normalize(feedInfo::getPublisherUrl, feedInfo::setPublisherUrl);
        normalize(feedInfo::getVersion, feedInfo::setVersion);
      }
      default -> {
        // no free-text field
      }
    }
  }

  /** A value that normalizes to empty is set to null. */
  private static void normalize(
    Supplier<String> getter,
    Consumer<String> setter
  ) {
    String value = getter.get();
    if (value == null) {
      return;
    }
    String normalized = GtfsTextUtil.normalize(value);
    if (normalized.isEmpty()) {
      setter.accept(null);
    } else if (!normalized.equals(value)) {
      setter.accept(normalized);
    }
  }

  private static void removeFields(
    EntitySchema entitySchema,
    Collection<String> excludedFields
  ) {
    Iterator<FieldMapping> iterator = entitySchema.getFields().iterator();
    while (iterator.hasNext()) {
      FieldMapping field = iterator.next();
      Collection<String> fieldNames = new ArrayList<>();
      field.getCSVFieldNames(fieldNames);
      String fieldName = fieldNames.stream().findFirst().orElse("");
      if (excludedFields.contains(fieldName)) {
        iterator.remove();
      }
    }
  }
}
