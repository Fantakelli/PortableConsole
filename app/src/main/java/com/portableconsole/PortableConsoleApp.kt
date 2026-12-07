package com.portableconsole

import android.app.Application
import com.portableconsole.data.repository.InMemoryGameRepository
import com.portableconsole.domain.repository.GameRepository

/** Manual dependency container: no DI framework needed at this size. */
class AppContainer {
    val gameRepository: GameRepository by lazy { InMemoryGameRepository() }
}

class PortableConsoleApp : Application() {
    val container by lazy { AppContainer() }
}
