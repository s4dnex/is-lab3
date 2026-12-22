const dateTime = new Intl.DateTimeFormat('en-GB', {dateStyle: 'medium', timeStyle: 'short'})
const date = new Intl.DateTimeFormat('en-GB', {dateStyle: 'medium'})
const shortDateTime = new Intl.DateTimeFormat('en-GB', {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit'
})
const time = new Intl.DateTimeFormat('en-GB', {timeStyle: 'short'})
const preciseTime = new Intl.DateTimeFormat('en-GB', {timeStyle: 'medium'})

export function formatDateTime(value: string): string {
    return dateTime.format(new Date(value))
}

export function formatShortDateTime(value: string): string {
    const moment = new Date(value)
    return moment.getFullYear() === new Date().getFullYear() ? shortDateTime.format(moment) : dateTime.format(moment)
}

export function formatDate(value: string): string {
    return date.format(new Date(`${value}T00:00:00`))
}

export function formatTime(value: Date): string {
    return time.format(value)
}

/** The time with seconds, for what changes more often than once a minute. */
export function formatPreciseTime(value: Date): string {
    return preciseTime.format(value)
}

export function formatEnum(value: string): string {
    const words = value.toLowerCase().replaceAll('_', ' ')
    return words.charAt(0).toUpperCase() + words.slice(1)
}

/** The text as a sentence: it ends with a full stop. */
export function sentence(text: string): string {
    return /[.!?…]$/.test(text) ? text : `${text}.`
}

export function formatList(items: string[]): string {
    if (items.length <= 1) {
        return items.join('')
    }
    return `${items.slice(0, -1).join(', ')} and ${items.at(-1)}`
}
