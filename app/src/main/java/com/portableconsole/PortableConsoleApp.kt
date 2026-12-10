package com.portableconsole

import android.app.Application
import android.content.Context
import com.portableconsole.data.local.PortableConsoleDatabase
import com.portableconsole.data.repository.RoomEmulatorRepository
import com.portableconsole.data.repository.RoomGameRepository
import com.portableconsole.domain.repository.EmulatorRepository
import com.portableconsole.domain.repository.GameRepository

/** Manual dependency container: no DI framework needed at this size. */
class AppContainer(context: Context) {
    private val database by lazy { PortableConsoleDatabase.get(context) }
    val gameRepository: GameRepository by lazy { RoomGameRepository(database.gameDao()) }
    val emulatorRepository: EmulatorRepository by lazy { RoomEmulatorRepository(database.emulatorDao()) }
}

class PortableConsoleApp : Application() {
    val container by lazy { AppContainer(this) }
}
