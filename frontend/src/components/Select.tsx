import { Listbox, ListboxButton, ListboxOption, ListboxOptions } from '@headlessui/react';
import { CheckIcon, ChevronUpDownIcon } from '@heroicons/react/20/solid';
import { cn } from '@/lib/cn';

export interface SelectOption<V> {
  value: V;
  label: string;
  disabled?: boolean;
}

interface SelectProps<V extends string | number> {
  value: V | null;
  onChange: (value: V) => void;
  options: SelectOption<V>[];
  placeholder?: string;
  invalid?: boolean;
  disabled?: boolean;
  id?: string;
  className?: string;
}

/** Accessible single-select built on Headless UI Listbox. Controlled. */
export function Select<V extends string | number>({
  value,
  onChange,
  options,
  placeholder = 'Select…',
  invalid,
  disabled,
  id,
  className,
}: SelectProps<V>) {
  const selected = options.find((o) => o.value === value) ?? null;

  return (
    <Listbox value={value ?? undefined} onChange={onChange} disabled={disabled}>
      <div className={cn('relative', className)}>
        <ListboxButton
          id={id}
          className={cn(
            'relative w-full cursor-default rounded-md border bg-white py-2 pl-3 pr-9 text-left text-sm shadow-sm outline-none transition focus:ring-2',
            invalid
              ? 'border-red-400 focus:border-red-500 focus:ring-red-200'
              : 'border-slate-300 focus:border-amber-500 focus:ring-amber-200',
            'disabled:cursor-not-allowed disabled:bg-slate-50',
          )}
        >
          <span className={cn('block truncate', !selected && 'text-slate-400')}>
            {selected ? selected.label : placeholder}
          </span>
          <span className="pointer-events-none absolute inset-y-0 right-0 flex items-center pr-2">
            <ChevronUpDownIcon className="h-5 w-5 text-slate-400" aria-hidden="true" />
          </span>
        </ListboxButton>
        <ListboxOptions
          anchor="bottom start"
          className="z-50 mt-1 max-h-60 w-[var(--button-width)] overflow-auto rounded-md border border-slate-200 bg-white py-1 text-sm shadow-lg focus:outline-none"
        >
          {options.length === 0 && <div className="px-3 py-2 text-slate-400">No options</div>}
          {options.map((option) => (
            <ListboxOption
              key={String(option.value)}
              value={option.value}
              disabled={option.disabled}
              className="group flex cursor-default items-center justify-between px-3 py-2 data-[focus]:bg-amber-50 data-[disabled]:opacity-40"
            >
              <span className="block truncate group-data-[selected]:font-semibold">
                {option.label}
              </span>
              <CheckIcon
                className="hidden h-4 w-4 shrink-0 text-amber-600 group-data-[selected]:block"
                aria-hidden="true"
              />
            </ListboxOption>
          ))}
        </ListboxOptions>
      </div>
    </Listbox>
  );
}
