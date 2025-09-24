$(document).ready(function () {
	const $addOptionBtn = $('#add-option-btn');
	const $optionsContainer = $('#poll-options-container');
	let optionCount = 2;

	// This is the template for a new option input field with a remove button
	const createOptionElement = () => {
		optionCount++;

		const $newInput = $('<input>', {
			type: 'text',
			name: 'options[]',
			class: 'flex-grow mb-2 px-3 py-2 border border-slate-300 rounded-md shadow-sm placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500',
			placeholder: `Option ${optionCount}`,
			required: true
		});

		const $removeBtn = $('<button>', {
			type: 'button',
			class: 'p-2 text-slate-500 hover:text-red-600 transition-colors',
			html: '<svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20" xmlns="http://www.w3.org/2000/svg"><path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd"></path></svg>'
		});

		const $newOptionDiv = $('<div>', {
			class: 'flex items-center space-x-2 animate-fade-in'
		}).append($newInput, $removeBtn);

		// Event listener to remove the option
		$removeBtn.on('click', function () {
			$newOptionDiv.remove();
			// You might want to re-number placeholders if you remove an item from the middle, but it's optional.
		});

		return $newOptionDiv;
	};

	// Add a new option field when the button is clicked
	$addOptionBtn.on('click', function () {
		const $newOption = createOptionElement();
		$optionsContainer.append($newOption);
		// Set focus to the newly created input
		$newOption.find('input').focus();
	});

	// Optional: Simple fade-in animation for new elements
	$('<style>').html(`
		@keyframes fade-in {
			from { opacity: 0; transform: translateY(-10px); }
			to { opacity: 1; transform: translateY(0); }
		}
		.animate-fade-in {
			animation: fade-in 0.3s ease-out forwards;
		}
	`).appendTo('head');
});