module.exports = {
	content: [
		'./src/main/resources/templates/**/*.html'
	],
	safelist: [
		'opacity-50',
		'text-emerald-600',
		'text-rose-500'
	],
	theme: {
		extend: {
			fontFamily: {
				sans: ['Manrope', 'ui-sans-serif', 'system-ui']
			},
			colors: {
				brand: {
					50: '#f0fbfb',
					100: '#d7f4f3',
					200: '#afe6e6',
					300: '#7ed1d2',
					400: '#50b4b7',
					500: '#37979d',
					600: '#2c7b83',
					700: '#27636a',
					800: '#255158',
					900: '#22444a'
				},
				skyline: {
					50: '#f5f9fd',
					100: '#e7f0fa',
					200: '#cadff0',
					300: '#9fc6e3',
					400: '#71a9d1',
					500: '#4f8ebc',
					600: '#3d7299',
					700: '#355d7d',
					800: '#314f69',
					900: '#2e4358'
				}
			},
			boxShadow: {
				soft: '0 20px 45px -24px rgba(34, 68, 74, 0.24)'
			}
		}
	},
	plugins: [
		require('@tailwindcss/forms'),
		require('@tailwindcss/typography')
	]
};