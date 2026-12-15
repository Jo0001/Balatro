const RANKS = {
  TWO: '2', THREE: '3', FOUR: '4', FIVE: '5', SIX: '6', SEVEN: '7', EIGHT: '8',
  NINE: '9', TEN: '10', JACK: 'J', QUEEN: 'Q', KING: 'K', ACE: 'A'
}

const app = Vue.createApp({
  data() {
    return {
      game: null,        // last state message of the server
      connected: false,
      deckOpen: false,   // only on this device, the others can keep playing
      toast: ''
    }
  },

  computed: {
    playing() { return this.game?.phase === 'Playing' },
    anySelected() { return this.game.handCards.some(card => card.selected) },
    canPlay() { return this.playing && this.anySelected && this.game.hands > 0 },
    canDiscard() { return this.playing && this.anySelected && this.game.discards > 0 },

    // the phase DeckView means that the deck was opened in the desktop gui or tui
    deckVisible() { return !!this.game && (this.deckOpen || this.game.phase === 'DeckView') },
    deckBySuit() {
      return [0, 13, 26, 39].map(start => this.game.deck.slice(start, start + 13))
    },

    overlay() {
      const game = this.game
      switch (game?.phase) {
        case 'RoundWon':
          return { title: 'Round won!', text: `Reward: ${game.reward}$`, button: 'Next round', action: 'next' }
        case 'GameOver':
          return { title: 'Game over', text: `Score ${game.score}/${game.goal}`, button: 'Restart', action: 'restart' }
        case 'GameWon':
          return { title: 'Congratulations!', text: 'You won the Game', button: 'New run', action: 'restart' }
        default:
          return null
      }
    }
  },

  watch: {
    overlay(overlay) { if (overlay) this.deckOpen = false },
    deckVisible: 'focusDialog',
    'overlay.title': 'focusDialog'
  },

  mounted() {
    this.connect()
    window.addEventListener('keydown', this.onKey)
    // phones close the connection while the browser is in the background
    document.addEventListener('visibilitychange', () => {
      if (!document.hidden && !this.connected) this.connect()
    })
  },

  methods: {
    connect() {
      clearTimeout(this.retryTimer)
      if (this.socket && this.socket.readyState <= WebSocket.OPEN) return

      const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
      const socket = new WebSocket(`${protocol}://${location.host}/ws`)
      this.socket = socket
      let first = true // an error from before we joined is not interesting

      socket.onmessage = event => {
        const message = JSON.parse(event.data)
        if (message.type === 'error') {
          this.showToast(message.message)
        } else if (message.type === 'state') {
          this.game = message
          this.connected = true
          if (message.lastError && !first) this.showToast(message.lastError)
          first = false
        }
      }
      socket.onclose = () => {
        this.connected = false
        this.retryTimer = setTimeout(this.connect, 1500)
      }
    },

    send(type, data = {}) {
      if (this.connected) this.socket.send(JSON.stringify({ type, ...data }))
    },

    select(number) { this.send('select', { cards: [number] }) },

    closeDeck() {
      this.deckOpen = false
      if (this.game.phase === 'DeckView') this.send('back')
    },

    // same keys as in the desktop gui
    onKey(event) {
      if (!this.game || event.repeat || event.ctrlKey || event.metaKey || event.altKey) return
      const key = event.key.toLowerCase()

      if (this.deckVisible) {
        if (key === 'b' || key === 'escape') this.closeDeck()
        return
      }
      if (key === 'u') this.send('undo')
      else if (key === 'r') this.send('redo')
      else if (key === 'n' && this.game.phase === 'RoundWon') this.send('next')
      else if (!this.playing) return
      else if (key === 'p' && this.canPlay) this.send('play')
      else if (key === 'd' && this.canDiscard) this.send('discard')
      else if (key === 'v') this.deckOpen = true
      else if (key >= '1' && key <= String(this.game.handCards.length)) this.select(Number(key))
    },

    focusDialog() {
      this.$nextTick(() => document.querySelector('[role=dialog] [autofocus]')?.focus({ preventScroll: true }))
    },

    showToast(text) {
      this.toast = text
      clearTimeout(this.toastTimer)
      this.toastTimer = setTimeout(() => { this.toast = '' }, 3000)
    },

    dollars(amount) { return amount === 0 || amount >= 5 ? `${amount}$` : '$'.repeat(amount) },

    cardName(card) { return `${card.rank.toLowerCase()} of ${card.suit.toLowerCase()}` }
  }
})

app.component('playing-card', {
  props: ['card'],
  template: '#playing-card',
  computed: { rank() { return RANKS[this.card.rank] } }
})

app.component('stat-tile', { props: ['label', 'value'], template: '#stat-tile' })

app.mount('#app')
