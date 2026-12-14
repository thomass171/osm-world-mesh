package de.yard.threed;

import de.yard.threed.osm2scenery.MeshServiceFacade;

@FunctionalInterface
public interface MeshServiceFactory {
    MeshServiceFacade createMeshService();
}
