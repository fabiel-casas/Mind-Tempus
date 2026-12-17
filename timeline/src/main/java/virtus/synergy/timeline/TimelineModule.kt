package virtus.synergy.timeline

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val timelineModule = module {
    viewModelOf(::TimelineViewModel)
}
