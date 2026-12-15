package com.polyglotmesh.data;

import static org.assertj.core.api.Assertions.assertThat;

import com.polyglotmesh.model.ExecutionRequest;
import com.polyglotmesh.model.ExecutionResult;
import com.polyglotmesh.model.ExecutionStatus;
import com.polyglotmesh.model.Language;
import com.polyglotmesh.service.PolyglotExecutionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "polyglotmesh.hello=false")
class DataBindingTest {

    @Autowired
    private PolyglotExecutionService service;

    @Test
    void selectedDatasetIsVisibleAsGlobal() {
        ExecutionResult result = service.execute(
                new ExecutionRequest(Language.PYTHON, "print(len(dataset))", "products"));

        assertThat(result.status()).isEqualTo(ExecutionStatus.SUCCESS);
        assertThat(result.output().trim()).isEqualTo("8");
    }

    @Test
    void pythonCanQueryThroughTheDbObject() {
        String code = """
                rows = db.find("products", "category", "electronics")
                print(len(rows))
                """;
        ExecutionResult result = service.execute(new ExecutionRequest(Language.PYTHON, code, null));

        assertThat(result.status()).isEqualTo(ExecutionStatus.SUCCESS);
        assertThat(result.output().trim()).isEqualTo("3");
    }

    @Test
    void unknownCollectionReportsAnError() {
        ExecutionResult result = service.execute(
                new ExecutionRequest(Language.PYTHON, "db.find('missing')", null));

        assertThat(result.status()).isEqualTo(ExecutionStatus.ERROR);
        assertThat(result.error()).contains("Unknown collection");
    }
}
