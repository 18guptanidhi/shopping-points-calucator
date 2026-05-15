# Points Calculator based on customer transactions
#A retailer offers a rewards program to its customers, awarding points based on each recorded purchase.

A customer receives 2 points for every dollar spent over $100 in each transaction, plus 1 point for every dollar
spent between $50 and $100 in each transaction.
(e.g. a $120 purchase = 2x$20 + 1x$50 = 90 points).

Given a record of every transaction during a three-month period, calculate the reward points earned for each
customer per month and total.

- H2 in-memory database to store the information.
- check H2 data base console - http://localhost:8080/h2-console/
- use jdbc url - jdbc:h2:mem:testdb
- password is sa_pass
- data.sql contains mock data for fast testing
- Main class : PointsCalculatorApplication
- http://localhost:8080/customers - retrieve all customers
- http://localhost:8080/customers/101 - retrieve customer with id 101
- http://localhost:8080/customers/101/transactions - retrieve all transactions of customer 101 
- http://localhost:8080/customers/101/points/3 - 101 is customer id and 3 is no of months
- http://localhost:8080/customers/101/points/2
- http://localhost:8080/customers/101/points/1
- http://localhost:8080/customers/102/points/2
- http://localhost:8080/customers/103/points/3
- Invalid cases:
- http://localhost:8080/customers/105/points/3 - no customer of id 105
- http://localhost:8080/customers/101/points/0 - invalid month
- http://localhost:8080/customers/104/transactions - no transactions for customer

```
```