package de.yard.threed.osm2mesh.testutils;

import de.yard.threed.AbstractSceneryTest;
import de.yard.threed.osm2scenery.MeshServiceFacade;
import org.junit.jupiter.api.BeforeEach;

public abstract class DefaultMockingSceneryTest extends AbstractSceneryTest {

    protected MeshServiceFacade meshServiceFacade;

    /**
     * Not in the constructor because for Spring based tests the application context isn't available before.
     * Superclass @BeforeEach runs before those of subclasses.
     */
    @BeforeEach
    public void setUpMeshServiceFacade() {
        meshServiceFacade = getMeshServiceFactory().createMeshService();
    }
}
