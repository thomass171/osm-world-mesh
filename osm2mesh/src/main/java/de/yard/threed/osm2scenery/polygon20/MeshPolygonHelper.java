package de.yard.threed.osm2scenery.polygon20;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The nodes of a way polygon are the left line in way direction followed by the right line in opposite direction
 * (see JtsUtil.processWayOutlines()) and the closing node.
 */
public class MeshPolygonHelper {

    /**
     * The left line of a way polygon in way direction.
     */
    public static List<MeshPolygonNode> getLeftLineOfWay(MeshPolygon polygon) {
        List<MeshPolygonNode> result = new java.util.ArrayList<>();
        List<MeshPolygonNode> polygonNodes = polygon.getPolygonNodesSortedByIndex();
        for (int i = 0; i < polygonNodes.size() / 2; i++) {
            result.add(polygonNodes.get(i));
        }
        return result;
    }

    /**
     * The right line of a way polygon in way direction.
     */
    public static List<MeshPolygonNode> getRightLineOfWay(MeshPolygon polygon) {
        List<MeshPolygonNode> polygonNodes = polygon.getPolygonNodesSortedByIndex();
        // without the closing node
        List<MeshPolygonNode> result = new ArrayList<>(polygonNodes.subList(polygonNodes.size() / 2, polygonNodes.size() - 1));
        Collections.reverse(result);
        return result;
    }

    /**
     * The first polygon of the given type, null if there is none.
     */
    public static MeshPolygon findPolygonOfType(List<? extends MeshPolygon> polygons, MeshPolygonType type) {
        for (MeshPolygon p : polygons) {
            if (p.getType() == type) {
                return p;
            }
        }
        return null;
    }

    public static List<MeshPolygon> getPolygonsOfType(List<? extends MeshPolygon> polygons, MeshPolygonType type) {
        return polygons.stream()
                .filter(p -> p.getType() == type)
                .map(p -> (MeshPolygon) p)
                .toList();
    }
}
