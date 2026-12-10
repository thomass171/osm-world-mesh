package de.yard.threed.osm2scenery.polygon20;

import java.util.List;

public class MeshPolygonHelper {

    public static List<MeshPolygonNode> getLeftLineOfWay(MeshPolygon polygon) {
        List<MeshPolygonNode> result = new java.util.ArrayList<>();
        List<MeshPolygonNode> polygonNodes = polygon.getPolygonNodesSortedByIndex();
        for (int i = 0; i < polygonNodes.size() / 2; i++) {
            result.add(polygonNodes.get(i));
        }
        return result;
    }
}
