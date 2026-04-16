# NoLib Library Projects

This project is a study to write a library management system with DB integration, web front end for end users to check the status of books
and a client for librarians.

The library has multiple locations, so the servers and clients also need to be able to handle that.

## Limitations

If possible, I want to implement everything with just the core libraries of each language, without any additional ones.

## Requirements

### General

#### Authentication

Initially, any security is fine.
Integrate JSON web token into the server.
If there is a valid JWT present, no rate limit applies to the requests.
If the JWT is missing (web client), the user can only send a request 1/minute.
My JWT implementation should be unit tested against a widely used JWT implementation for the language.

#### DB

I will start with a file based DB but I would like to move each project to an actual DB in the end.
Probably Postgres.

#### SSL

First iterations without is fine, but I want to add that as well.

#### Logging

Logs should be collected, with different levels and it should support CLI and file output at the same time.

### Server

#### `GET /book/search`

- Allows users to search for existing books
- Params should support GLOB or Regex for strings
- `genre` is a string enum (or key-value-pair if the language doesn't support string enums) that is synced with the server
- `releaseYearMin` and `releaseYearMax` are inclusive

Request:
```
/search?author=...&releaseYearMin=...&releaseYearMax=...&title=...&genre=...
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }], // null or empty => no errors
    response: [{
        id: string,
        title: string,
        author: [string],
        releaseDate: datetime,
        genre: [
            GENRE
        ]
    }]
}
```

#### `GET /book/{id}`

- Returns the book with a given ID
- `genre` and `location` are string enums (or key-value-pairs if the language doesn't support string enums) that are synced with the server

Request:
```
/book/12345678-1234-1234-1234-123412341234
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }], // null or empty => no errors
    response: [{
        title: string,
        author: [string],
        releaseDate: string,
        genre: [
            GENRE
        ],
        availabilityStatus: Map<Location, {
            maxAvailable: int,
            currentlyAvailable: int
        }>
    }]
}
```

#### `PUT /book/{id}`

- Sets a copy of the book to be borrowed
- This API requires authentication

Request:
```
/book/12341234-1234-1234-1234-123412341234
{
    borrower: string
}
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }] // null or empty => no errors
}
```

#### `POST /user`

- Creates a new customer for the library
- This API requires authentication

Request:
```
/user
{
    name: string,
    dob: date || string, // depending on the language, handling can differ
    address: [string] // multiline
}
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }], // null or empty => no errors
    response: [{
        id: string
    }]
}
```

#### `GET /user/search`

- Allows searching for users
- This API requries authentication
- `name` and `address` support Regex or Glob
- `dobMin` and `dobMax` are inclusive

Request:
```
/user/search?name=...&address=...&dobMin=...&dobMax
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }], // null or empty => no errors
    response: [{
        id: string,
        name: string,
        dob: date || string
    }]
}
```

#### `GET /user/{id}`

- Allows searching for users
- This API requries authentication
- `name` and `address` support Regex or Glob
- `dobMin` and `dobMax` are inclusive

Request:
```
/user/12341234-1234-1234-1234-123412341234
```

Response:
```
{
    errors: [{
        code: int,
        msg: string
    }], // null or empty => no errors
    response: [{
        id: string,
        name: string,
        dob: date || string,
        address: [string] // multiline
        borrowed: [{
            id: string,
            title: string,
            author: [string],
            borrowedSince: datetime
        }]
    }]
}
```
