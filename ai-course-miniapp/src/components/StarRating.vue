<template>
	<view class="star-rating">
		<view
			v-for="i in maxStars"
			:key="i"
			class="star"
			:class="{ active: i <= currentRating, half: i - 0.5 === currentRating }"
			@tap="selectStar(i)"
		>
			<text class="star-icon">{{ i <= currentRating ? '★' : '☆' }}</text>
		</view>
		<text class="rating-text" v-if="showText && ratingText">{{ ratingText }}</text>
	</view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
	rating: { type: Number, default: 5 },
	maxStars: { type: Number, default: 5 },
	size: { type: Number, default: 28 },
	color: { type: String, default: '#faad14' },
	activeColor: { type: String, default: '#faad14' },
	disabled: { type: Boolean, default: false },
	showText: { type: Boolean, default: false }
})

const emit = defineEmits(['update'])

const currentRating = computed(() => props.rating)

const ratingText = computed(() => {
	const map = { 1: '很差', 2: '较差', 3: '一般', 4: '满意', 5: '很棒' }
	return map[currentRating.value] || ''
})

function selectStar(i) {
	if (props.disabled) return
	emit('update', i)
}
</script>

<style lang="scss" scoped>
.star-rating {
	display: inline-flex;
	align-items: center;
	gap: 4rpx;
}

.star {
	display: inline-flex;
	align-items: center;
	justify-content: center;
	padding: 2rpx;
}

.star-icon {
	font-size: v-bind(size + 'rpx');
	color: v-bind(color);
	transition: transform 0.15s;
}

.star.active .star-icon {
	color: v-bind(activeColor);
}

.star:active .star-icon {
	transform: scale(1.2);
}

.rating-text {
	font-size: 22rpx;
	color: #999;
	margin-left: 8rpx;
}
</style>
