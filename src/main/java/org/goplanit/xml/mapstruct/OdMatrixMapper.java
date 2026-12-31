package org.goplanit.xml.mapstruct;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ObjectFactory;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Base mapping for the top level. Nested elements are mapped separately, as they would not be populated properly
 * here.
 * <p>
 *   Awkward manual mapping is needed: the xsd defines a polymorphic base matrix with derived extensions, which
 *   MapStruct cannot handle out of the box.
 * </p>
 * <p>
 *   v1 has no zone order. A v1 row matrix's columns followed its rows, so it gets a zone order from its rows' refs in
 *   the order listed. Other v1 matrices give no zone order and are left without one.
 * </p>
 */
@Mapper(uses = { OdCellByCellMatrixNestedElementsMapper.class,
    OdRawMatrixNestedElementsMapper.class, OdRowMatrixNestedElementsMapper.class })
public interface OdMatrixMapper {

  OdMatrixMapper INSTANCE = Mappers.getMapper(OdMatrixMapper.class);
  org.goplanit.xml.generated.v2.ObjectFactory V2_FACTORY = new org.goplanit.xml.generated.v2.ObjectFactory();

  /**
   * Manual delegation ensures we cast to the subclass so MapStruct
   * can see the subclass-specific fields (o, values, odrow).
   */
  default org.goplanit.xml.generated.v2.XMLElementOdMatrix toV2(
      org.goplanit.xml.generated.v1.XMLElementOdMatrix source) {

    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdCellByCellMatrix) {
      return map((org.goplanit.xml.generated.v1.XMLElementOdCellByCellMatrix) source);
    }
    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdRawMatrix) {
      return map((org.goplanit.xml.generated.v1.XMLElementOdRawMatrix) source);
    }
    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdRowMatrix) {
      return map((org.goplanit.xml.generated.v1.XMLElementOdRowMatrix) source);
    }
    return null;
  }

  /**
   * This replaces the logic in your PolymorphicResolver.
   * MapStruct calls this automatically to instantiate the target object.
   */
  @ObjectFactory
  default org.goplanit.xml.generated.v2.XMLElementOdMatrix create(org.goplanit.xml.generated.v1.XMLElementOdMatrix source) {
    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdCellByCellMatrix) {
      return V2_FACTORY.createXMLElementOdCellByCellMatrix();
    }
    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdRawMatrix) {
      return V2_FACTORY.createXMLElementOdRawMatrix();
    }
    if (source instanceof org.goplanit.xml.generated.v1.XMLElementOdRowMatrix) {
      return V2_FACTORY.createXMLElementOdRowMatrix();
    }

    return V2_FACTORY.createXMLElementOdMatrix();
  }

  // --- Explicit 1:1 Subclass Mappings ---
  // Since field names match (o -> o, d -> d, values -> values), no @Mapping is needed.
  // MapStruct uses the 'uses' mappers to convert the items within these fields.
  @Mapping(target = "zoneorder", ignore = true)
  org.goplanit.xml.generated.v2.XMLElementOdCellByCellMatrix map(
      org.goplanit.xml.generated.v1.XMLElementOdCellByCellMatrix source);

  @Mapping(target = "zoneorder", ignore = true)
  org.goplanit.xml.generated.v2.XMLElementOdRawMatrix map(
      org.goplanit.xml.generated.v1.XMLElementOdRawMatrix source);

  @Mapping(target = "zoneorder", ignore = true)
  org.goplanit.xml.generated.v2.XMLElementOdRowMatrix map(
      org.goplanit.xml.generated.v1.XMLElementOdRowMatrix source);

  /** separators tried for a zone order, in order of preference, the first not used in any zone ref is chosen */
  List<String> ZONE_ORDER_SEPARATORS = List.of(",", ";", " ", "|");

  /**
   * Give a v1 row matrix the zone order it was read with: its rows' refs in the order listed, as v1 row matrices' columns
   * followed their rows. Left without one when a row has no ref.
   *
   * @param source v1 row matrix
   * @param target v2 row matrix
   */
  @AfterMapping
  default void addZoneOrderFromRows(
      org.goplanit.xml.generated.v1.XMLElementOdRowMatrix source,
      @MappingTarget org.goplanit.xml.generated.v2.XMLElementOdRowMatrix target) {
    var refs = source.getOdrows().stream().map(org.goplanit.xml.generated.v1.Odrow::getRef)
        .collect(Collectors.toList());
    if (refs.isEmpty() || refs.stream().anyMatch(Objects::isNull)) {
      return;
    }
    var separator = ZONE_ORDER_SEPARATORS.stream()
        .filter(candidate -> refs.stream().noneMatch(ref -> ref.contains(candidate))).findFirst().orElse(null);
    if (separator == null) {
      return;
    }
    var zoneOrder = V2_FACTORY.createZoneOrderType();
    zoneOrder.setValue(String.join(separator, refs));
    if (!separator.equals(",")) {
      zoneOrder.setSep(separator);
    }
    target.setZoneorder(zoneOrder);
  }

}