package dev.marcosfarias.pokedex.ui.pokedex

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import dev.marcosfarias.pokedex.database.dao.PokemonDAO
import dev.marcosfarias.pokedex.model.Pokemon
import dev.marcosfarias.pokedex.repository.PokemonService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import io.qameta.allure.Description

class PokedexViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val pokemonDAO: PokemonDAO = mockk(relaxed = true)
    private val pokemonService: PokemonService = mockk()
    private val pokemonListCall: Call<List<Pokemon>> = mockk()

    @Test
    @Description("Load pokemon list from API")
    fun `load pokemon list`() {

        every { pokemonService.get() } returns pokemonListCall
        every { pokemonListCall.enqueue(any()) } answers {}

        PokedexViewModel(pokemonDAO, pokemonService)

        verify { pokemonService.get() }
        verify { pokemonListCall.enqueue(any()) }
    }

    @Test
    @Description("Save pokemons after successful request")
    fun `save pokemons after successful request`() {

        val pokemons = listOf(
            mockk<Pokemon>(),
            mockk<Pokemon>()
        )

        every { pokemonService.get() } returns pokemonListCall

        every { pokemonListCall.enqueue(any()) } answers {
            val callback = firstArg<Callback<List<Pokemon>>>()

            callback.onResponse(
                pokemonListCall,
                Response.success(pokemons)
            )
        }

        PokedexViewModel(pokemonDAO, pokemonService)

        Thread.sleep(300)

        verify { pokemonDAO.add(pokemons) }
    }

    @Test
    @Description("Do not save pokemons when response is empty")
    fun `do not save pokemons when response is empty`() {

        every { pokemonService.get() } returns pokemonListCall

        every { pokemonListCall.enqueue(any()) } answers {
            val callback = firstArg<Callback<List<Pokemon>>>()

            callback.onResponse(
                pokemonListCall,
                Response.success(null)
            )
        }

        PokedexViewModel(pokemonDAO, pokemonService)

        Thread.sleep(300)

        verify(exactly = 0) {
            pokemonDAO.add(any())
        }
    }

    @Test
    @Description("Do not save pokemons when request fails")
    fun `do not save pokemons when request fails`() {

        every { pokemonService.get() } returns pokemonListCall

        every { pokemonListCall.enqueue(any()) } answers {
            val callback = firstArg<Callback<List<Pokemon>>>()

            callback.onFailure(
                pokemonListCall,
                RuntimeException("Network error")
            )
        }

        PokedexViewModel(pokemonDAO, pokemonService)

        Thread.sleep(300)

        verify(exactly = 0) {
            pokemonDAO.add(any())
        }
    }

    @Test
    @Description("Get pokemons from database")
    fun `get pokemons from database`() {

        every { pokemonService.get() } returns pokemonListCall
        every { pokemonListCall.enqueue(any()) } answers {}

        every { pokemonDAO.all() } returns mockk()

        val viewModel = PokedexViewModel(
            pokemonDAO,
            pokemonService
        )

        viewModel.getListPokemon()

        verify { pokemonDAO.all() }
    }
}