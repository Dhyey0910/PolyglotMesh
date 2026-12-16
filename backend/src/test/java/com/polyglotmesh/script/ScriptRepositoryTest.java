package com.polyglotmesh.script;

import static org.assertj.core.api.Assertions.assertThat;

import com.polyglotmesh.model.Language;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "polyglotmesh.hello=false")
class ScriptRepositoryTest {

    @Autowired
    private ScriptRepository repository;

    @Test
    void savedScriptCanBeLoadedAgain() {
        Script saved = repository.save(new Script("pricing", Language.PYTHON, "print('ok')"));

        Script loaded = repository.findById(saved.getId()).orElseThrow();
        assertThat(loaded.getName()).isEqualTo("pricing");
        assertThat(loaded.getLanguage()).isEqualTo(Language.PYTHON);
        assertThat(loaded.getUpdatedAt()).isNotNull();
    }

    @Test
    void newestScriptComesFirst() throws InterruptedException {
        repository.save(new Script("older", Language.JAVASCRIPT, "1"));
        Thread.sleep(5);
        Script newer = repository.save(new Script("newer", Language.JAVASCRIPT, "2"));

        assertThat(repository.findAllByOrderByUpdatedAtDesc().get(0).getId()).isEqualTo(newer.getId());
    }
}
