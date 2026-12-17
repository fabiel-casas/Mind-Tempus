package virtus.synergy.repository;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a6@\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u0007\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a6@\u00a2\u0006\u0002\u0010\u0006J\u000e\u0010\b\u001a\u00020\tH\u00a6@\u00a2\u0006\u0002\u0010\nJ\b\u0010\u000b\u001a\u00020\u0005H&J\b\u0010\f\u001a\u00020\u0005H&\u00a8\u0006\r\u00c0\u0006\u0003"}, d2 = {"Lvirtus/synergy/repository/SettingsRepository;", "", "saveNotificationTime", "", "hour", "Ljava/time/ZonedDateTime;", "(Ljava/time/ZonedDateTime;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "saveEmojiTime", "getSettings", "Lvirtus/synergy/repository/model/SettingsPreferences;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getNotificationTime", "getEmojiTime", "repository_debug"})
public abstract interface SettingsRepository {
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object saveNotificationTime(@org.jetbrains.annotations.NotNull()
    java.time.ZonedDateTime hour, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object saveEmojiTime(@org.jetbrains.annotations.NotNull()
    java.time.ZonedDateTime hour, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getSettings(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super virtus.synergy.repository.model.SettingsPreferences> $completion);
    
    @org.jetbrains.annotations.NotNull()
    public abstract java.time.ZonedDateTime getNotificationTime();
    
    @org.jetbrains.annotations.NotNull()
    public abstract java.time.ZonedDateTime getEmojiTime();
}