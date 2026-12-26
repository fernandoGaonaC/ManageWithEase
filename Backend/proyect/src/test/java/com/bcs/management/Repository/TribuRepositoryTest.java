package com.bcs.management.Repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import com.bcs.management.Entity.Tribu;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class TribuRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TribuRepository tribuRepository;

    @Test
    void testGuardarTribu() {
       
        Tribu tribu = new Tribu();
        tribu.setCodigo("TEC-01");
        tribu.setNombre("Tribu Tecnología");
   
        Tribu tribuGuardada = tribuRepository.save(tribu);

        // Limpiamos la caché de JPA para forzar lectura real desde la BD
        entityManager.flush();
        entityManager.clear();

        // 3. Then: Consultar y verificar
        Optional<Tribu> tribuEncontrada = tribuRepository.findById(tribuGuardada.getId_tribu());
        
        assertThat(tribuEncontrada).isPresent();
        assertThat(tribuEncontrada.get().getNombre()).isEqualTo("Tribu Tecnología");
        assertThat(tribuEncontrada.get().getCodigo()).isEqualTo("TEC-01");
        assertThat(tribuEncontrada.get().getLider()).isNull();
    }
}
