package com.example.homeappliances.utils

object Constants {
    // Standard UUID for SPP (Serial Port Profile)
    const val SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB"
    
    // Commands to send
    const val CMD_LAMP_ON = "LAMP:ON\n"
    const val CMD_LAMP_OFF = "LAMP:OFF\n"
    const val CMD_PLUG_ON = "PLUG:ON\n"
    const val CMD_PLUG_OFF = "PLUG:OFF\n"
    
    // Incoming prefixes
    const val PREFIX_TEMP = "TEMP:"
    const val PREFIX_DOOR = "DOOR:"
    
    // Door states
    const val DOOR_OPEN = "OPEN"
    const val DOOR_CLOSED = "CLOSED"
}
