<h2>Price retrieving Telegram bot</h2>
<p>You can use this bot for getting price from sites by selectors</p>

Commands:
* /start - start timer
* /stop - stop notification timer
* /info - show price info
* /clear - clear sites
* /timer - set timer
* /add_site or /add - add site for price watching. Example: /add_site https://5element.by/products/850465-monitor-aoc-q27b3cf2 .p-price__actual
* /ads - show price information

How to start:
1. Set up your telegram.bot.token in service.properties
2. Run docker-compose.yml for start mongo server with default parameters
3. Use IDE for run or ```gradle build``` and ```java -jar /build/libs/gsm-arena-bot.jar```