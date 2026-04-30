package com.br.planet.service;

import com.br.planet.domain.Planet;
import com.br.planet.domain.PlanetRepository;
import org.instancio.Instancio;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static com.br.planet.commons.PlanetConstants.INVALID_PLANET;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, InstancioExtension.class})
public class PlanetServiceTest {

    @InjectMocks
    private PlanetService planetService;
    @Mock
    private PlanetRepository planetRepository;

    @Test
    public void createPlanet_WithValidData_ReturnsPlanet() {
        Planet planet = Instancio.create(Planet.class);

        when(planetRepository.save(planet)).thenReturn(planet);

        Planet sut = planetService.create(planet);

        assertThat(sut).isEqualTo(planet);
    }

    @Test
    public void createPlanet_WithInvalidData_ThrowsException() {
        when(planetRepository.save(INVALID_PLANET)).thenThrow(RuntimeException.class);

        assertThatThrownBy(() -> planetService.create(INVALID_PLANET)).isInstanceOf(RuntimeException.class);
    }

    @Test
    public void getPlanet_ByExistingId_ReturnsPlanet() {
        Planet planet = Instancio.create(Planet.class);

        when(planetRepository.findById(planet.getId())).thenReturn(Optional.of(planet));

        Optional<Planet> sut = planetService.get(planet.getId());

        assertThat(sut).isNotEmpty();
        assertThat(sut.get()).isEqualTo(planet);
    }

    @Test
    public void getPlanet_ByUnexistingId_ReturnsEmpty() {
        Long unexistingId = Instancio.create(Long.class);

        when(planetRepository.findById(unexistingId)).thenReturn(Optional.empty());

        Optional<Planet> sut = planetService.get(unexistingId);

        assertThat(sut).isEmpty();
    }

    @Test
    public void getPlanet_ByExistingName_ReturnsPlanet() {
        Planet planet = Instancio.create(Planet.class);

        when(planetRepository.findByName(planet.getName())).thenReturn(Optional.of(planet));

        Optional<Planet> sut = planetService.getByName(planet.getName());

        assertThat(sut).isNotEmpty();
        assertThat(sut.get()).isEqualTo(planet);
    }

    @Test
    public void getPlanet_ByUnexistingName_ReturnsEmpty() {
        String unexistingName = Instancio.create(String.class);

        when(planetRepository.findByName(unexistingName)).thenReturn(Optional.empty());

        Optional<Planet> sut = planetService.getByName(unexistingName);

        assertThat(sut).isEmpty();
    }

    @Test
    public void removePlanet_WithExistingId_doesNotThrowAnyException() {
        Long existingId = Instancio.create(Long.class);

        assertThatCode(() -> planetService.remove(existingId))
                .doesNotThrowAnyException();
    }

    @Test
    public void removePlanet_WithUnexistingId_ThrowsException() {
        Long unexistingId = Instancio.create(Long.class);

        doThrow(new RuntimeException()).when(planetRepository).deleteById(unexistingId);

        assertThatThrownBy(() -> planetService.remove(unexistingId)).isInstanceOf(RuntimeException.class);
    }
}
