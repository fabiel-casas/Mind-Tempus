package virtus.synergy.repository.data;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u001b\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0005\u0010\u0006J\u0014\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0007J\u0014\u0010\r\u001a\u0004\u0018\u00010\f2\b\u0010\u000e\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lvirtus/synergy/repository/data/ZonedDateTimeTypeConverter;", "", "writeZoneOffset", "Ljava/time/ZoneId;", "readZoneOffset", "<init>", "(Ljava/time/ZoneId;Ljava/time/ZoneId;)V", "deserializer", "Lvirtus/synergy/repository/data/ZonedDateTimeDeserializer;", "write", "", "value", "Ljava/time/ZonedDateTime;", "read", "localDate", "repository_debug"})
public final class ZonedDateTimeTypeConverter {
    @org.jetbrains.annotations.NotNull()
    private final virtus.synergy.repository.data.ZonedDateTimeDeserializer deserializer = null;
    
    public ZonedDateTimeTypeConverter(@org.jetbrains.annotations.NotNull()
    java.time.ZoneId writeZoneOffset, @org.jetbrains.annotations.NotNull()
    java.time.ZoneId readZoneOffset) {
        super();
    }
    
    @androidx.room.TypeConverter()
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String write(@org.jetbrains.annotations.Nullable()
    java.time.ZonedDateTime value) {
        return null;
    }
    
    @androidx.room.TypeConverter()
    @org.jetbrains.annotations.Nullable()
    public final java.time.ZonedDateTime read(@org.jetbrains.annotations.Nullable()
    java.lang.String localDate) {
        return null;
    }
    
    public ZonedDateTimeTypeConverter() {
        super();
    }
}