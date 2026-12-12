package com.tidynamma.app.data.local

import androidx.room.TypeConverter
import com.tidynamma.app.data.model.DebrisType
import com.tidynamma.app.data.model.TicketStatus

class Converters {
    @TypeConverter
    fun fromDebrisType(value: DebrisType): String = value.name

    @TypeConverter
    fun toDebrisType(value: String): DebrisType = DebrisType.valueOf(value)

    @TypeConverter
    fun fromTicketStatus(value: TicketStatus): String = value.name

    @TypeConverter
    fun toTicketStatus(value: String): TicketStatus = TicketStatus.valueOf(value)
}
