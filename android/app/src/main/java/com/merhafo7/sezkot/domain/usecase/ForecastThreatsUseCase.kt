package com.merhafo7.sezkot.domain.usecase

import com.merhafo7.sezkot.domain.model.GuardDog
import com.merhafo7.sezkot.domain.model.ThreatKind
import com.merhafo7.sezkot.domain.model.Tractor

class ForecastThreatsUseCase(private val resolve: ResolveTurnUseCase) {

    fun predict(
        tractors: List<Tractor>,
        dogs: List<GuardDog>,
        roosterTarget: Int
    ): Map<Int, ThreatKind> {
        val out = LinkedHashMap<Int, ThreatKind>()
        tractors.forEach { out[resolve.stepTractor(it).cell] = ThreatKind.TRACTOR }
        dogs.forEach { out[resolve.stepDog(it, roosterTarget).cell] = ThreatKind.DOG }
        return out
    }
}
